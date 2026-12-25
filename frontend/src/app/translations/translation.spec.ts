import { HttpErrorResponse } from '@angular/common/http';
import { Language } from '../core/i18n/language-choice';
import { KeyTranslation, matching, rejectionsOf, Translation } from './translation';

const textIn = (language: Language, text: string, customized: Language[]): KeyTranslation => ({
  language,
  text,
  default_text: text,
  customized: customized.includes(language),
  overridden_default: null,
});
const translation = (key: string, pl: string, en: string, customized: Language[] = []): Translation => ({
  key,
  translations: [textIn('pl', pl, customized), textIn('en', en, customized)],
  locked: false,
});

describe('matching', () => {
  const all = [translation('common.save', 'Zapisz', 'Save'), translation('common.cancel', 'Anuluj', 'Cancel', ['pl'])];
  const keys = (text: string, show?: string) => matching(all, text, show).map(({ key }) => key);

  it('finds by the key and by the text in either language', () => {
    expect(keys('COMMON')).toEqual(['common.save', 'common.cancel']);
    expect(keys(' zapisz ')).toEqual(['common.save']);
    expect(keys('cancel')).toEqual(['common.cancel']);
  });

  it('leaves only the changed ones when asked', () => {
    expect(keys('', 'changed')).toEqual(['common.cancel']);
    expect(keys('save', 'changed')).toEqual([]);
  });

  it('leaves only those that lack a text in a language when asked', () => {
    expect(keys('', 'missing')).toEqual([]);
    expect(matching([...all, translation('common.new', '', 'New')], '', 'missing')).toHaveLength(1);
  });

  it('leaves only those whose default has changed since they were worded when asked', () => {
    const mine = translation('common.old', 'Moje', 'Mine', ['pl']);
    const outdated = {
      ...mine,
      translations: mine.translations.map(each => (each.customized ? { ...each, overridden_default: 'Stare' } : each)),
    };

    expect(matching([...all, outdated], '', 'outdated')).toEqual([outdated]);
  });
});

describe('rejectionsOf', () => {
  const refused = (args: object) =>
    new HttpErrorResponse({ status: 400, error: { code: 'errors.translation.import.rejected', args } });

  it('is what is wrong with each row, when the back end names them', () => {
    const rejections = [{ row: 3, key: 'common.save', language: 'pl', code: 'errors.translation.import.emptyMessage' }];

    expect(rejectionsOf(refused({ count: 1, rejections }))).toEqual(rejections);
    expect(rejectionsOf(refused({ expected: 'key, pl, en' }))).toEqual([]);
    expect(rejectionsOf(new Error('No network'))).toEqual([]);
  });
});
