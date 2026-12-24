import { readCookie, writeCookie } from './cookies';

describe('cookies', () => {
  it('reads what was written, and nothing under another name', () => {
    writeCookie('choice', 'a b;c');

    expect(readCookie('choice')).toBe('a b;c');
    expect(readCookie('cho')).toBeNull();
  });
});
