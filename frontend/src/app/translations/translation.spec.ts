import { HttpErrorResponse } from '@angular/common/http';
import { matching, rejectionsOf, Translation } from './translation';

const translation = (key: string, pl: string, en: string, customized: Translation['customized'] = []): Translation => ({
  key,
  messages: { pl, en },
  defaults: { pl, en },
  customized,
  outdated: {},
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
    const outdated = { ...translation('common.old', 'Moje', 'Mine', ['pl']), outdated: { pl: 'Stare' } };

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
