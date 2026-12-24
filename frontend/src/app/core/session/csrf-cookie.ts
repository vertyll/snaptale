/**
 * The cookie the back end hands the CSRF token over in. The `__Host-` prefix needs `Secure`, so on plain HTTP, as in
 * local development, the back end leaves it out.
 */
export function csrfCookieName(protocol: string): string {
  return protocol === 'https:' ? '__Host-XSRF-TOKEN' : 'XSRF-TOKEN';
}
