import { DOCUMENT } from '@angular/common';
import { inject, Injectable, signal } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { map, Observable, tap } from 'rxjs';
import { readCookie, writeCookie } from '../cookies';
import { KeycloakAccount, KeycloakPreferences } from '../keycloak';
import { Session } from '../session/session';

export const LANGUAGES = ['pl', 'en'] as const;
export type Language = (typeof LANGUAGES)[number];

/** Read by the back end, for the language of Keycloak's pages. */
const LANGUAGE_COOKIE = 'lang';

/** The language SnapTale is shown in. */
@Injectable({ providedIn: 'root' })
export class LanguageChoice {
  private readonly document = inject(DOCUMENT);
  private readonly translate = inject(TranslateService);
  private readonly preferences = inject(KeycloakPreferences);
  private readonly account = inject(KeycloakAccount);
  private readonly session = inject(Session);
  private readonly language = signal<Language>('pl');

  readonly current = this.language.asReadonly();

  /** Shows the language last chosen here or on Keycloak's pages, else the browser's, else Polish. */
  start(): Observable<void> {
    const candidates = [this.preferences.language(), readCookie(LANGUAGE_COOKIE), this.translate.getBrowserLang()];
    return this.show(candidates.map(known).find(language => language !== undefined) ?? 'pl');
  }

  /** Changes the language, here and on Keycloak's pages. */
  choose(language: Language): void {
    this.show(language).subscribe(() => {
      this.preferences.shareLanguage(language);
      if (this.session.signedIn()) {
        this.account.keepLanguage(language).subscribe();
      }
    });
  }

  private show(language: Language): Observable<void> {
    return this.translate.use(language).pipe(
      tap(() => {
        this.language.set(language);
        this.document.documentElement.lang = language;
        writeCookie(LANGUAGE_COOKIE, language);
      }),
      map(() => undefined),
    );
  }
}

function known(value: string | null | undefined): Language | undefined {
  return LANGUAGES.find(language => language === value);
}
