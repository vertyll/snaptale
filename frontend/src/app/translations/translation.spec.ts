import { HttpErrorResponse } from '@angular/common/http';
import { matching, rejectionsOf, Translation } from './translation';

const translation = (key: string, pl: string, en: string, customized = false): Translation => ({
  key,
  messages: { pl, en },
  defaults: { pl, en },
  customized,
  locked: false,
});

describe('matching', () => {
  const all = [translation('common.save', 'Zapisz', 'Save'), translation('common.cancel', 'Anuluj', 'Cancel', true)];
  const keys = (text: string, onlyChanged = false) => matching(all, text, onlyChanged).map(({ key }) => key);

  it('finds by the key and by the text in either language', () => {
    expect(keys('COMMON')).toEqual(['common.save', 'common.cancel']);
    expect(keys(' zapisz ')).toEqual(['common.save']);
    expect(keys('cancel')).toEqual(['common.cancel']);
  });

  it('leaves only the changed ones when asked', () => {
    expect(keys('', true)).toEqual(['common.cancel']);
    expect(keys('save', true)).toEqual([]);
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
