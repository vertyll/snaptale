const ONE_YEAR = 60 * 60 * 24 * 365;

export function readCookie(name: string): string | null {
  const prefix = `${name}=`;
  const entry = document.cookie.split('; ').find(cookie => cookie.startsWith(prefix));
  return entry ? decodeURIComponent(entry.slice(prefix.length)) : null;
}

/** Keeps a choice for a year. A `domain`, a parent of this host, shares it; without one only this host has it. */
export function writeCookie(name: string, value: string, domain?: string | null): void {
  const shared = domain ? `; Domain=${domain}` : '';
  const secure = location.protocol === 'https:' ? '; Secure' : '';
  document.cookie = `${name}=${encodeURIComponent(value)}; Path=/; Max-Age=${ONE_YEAR}; SameSite=Lax${shared}${secure}`;
}
