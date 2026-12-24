import { effect, inject, Injectable, signal } from '@angular/core';
import { UiScheme, UiTheme } from '@vertyll/ui/utilities';
import { readCookie, writeCookie } from '../cookies';

/**
 * What the person last chose, in SnapTale or on Keycloak's pages, which both read and write: a shared record rather
 * than a message, so the two agree however the person moves between them. The names end in the realm's, as Keycloak's
 * theme builds them: `realm` in `keycloak/realm-export.json`.
 */
const SHARED_LANGUAGE = 'ui_locale_snaptale';
const SHARED_THEME = 'ui_theme_snaptale';

/**
 * The domain a cookie shared with Keycloak lives under: the parent of this host. `localhost` and an IP address have
 * none, as every port there already shares cookies.
 */
export function sharedDomain(hostname: string): string | null {
  const labels = hostname.split('.');
  const isAddress = labels.every(label => /^\d+$/.test(label));
  return labels.length > 2 && !isAddress ? labels.slice(1).join('.') : null;
}

/** The language and the theme SnapTale shares with Keycloak's pages, both ways. */
@Injectable({ providedIn: 'root' })
export class KeycloakPreferences {
  private readonly theme = inject(UiTheme);
  private readonly started = signal(false);
  private readonly domain = sharedDomain(location.hostname);

  constructor() {
    effect(() => this.shareTheme(this.theme.scheme()));
  }

  /** Takes over the theme last chosen on Keycloak's pages, and shares each one chosen from then on. */
  start(): void {
    const theme = readCookie(SHARED_THEME);
    if (theme === 'system' || theme === 'light' || theme === 'dark') {
      this.theme.scheme.set(theme);
    }
    this.started.set(true);
  }

  language(): string | null {
    return readCookie(SHARED_LANGUAGE);
  }

  shareLanguage(language: string): void {
    writeCookie(SHARED_LANGUAGE, language, this.domain);
  }

  private shareTheme(scheme: UiScheme): void {
    if (this.started()) {
      writeCookie(SHARED_THEME, scheme, this.domain);
    }
  }
}
