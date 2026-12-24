import { sharedDomain } from './keycloak-preferences';

describe('sharedDomain', () => {
  it('is the parent of the host, which Keycloak lives under too', () => {
    expect(sharedDomain('app.example.com')).toBe('example.com');
  });

  it('is none where every port already shares cookies, nor for a domain of its own', () => {
    expect(['localhost', '127.0.0.1', 'example.com'].map(sharedDomain)).toEqual([null, null, null]);
  });
});
