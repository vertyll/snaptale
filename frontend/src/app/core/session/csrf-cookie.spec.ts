import { csrfCookieName } from './csrf-cookie';

describe('csrfCookieName', () => {
  it('has the prefix only where the cookie can be secure', () => {
    expect(csrfCookieName('https:')).toBe('__Host-XSRF-TOKEN');
    expect(csrfCookieName('http:')).toBe('XSRF-TOKEN');
  });
});
