import { DOCUMENT } from '@angular/common';
import { computed, inject, Injectable, signal } from '@angular/core';
import { TranslateLoader, TranslateService } from '@ngx-translate/core';
import { map, Observable, tap } from 'rxjs';
import { readCookie, writeCookie } from '../cookies';
import { KeycloakAccount, KeycloakPreferences } from '../keycloak';
import { Session } from '../session/session';

export const LANGUAGES = ['pl', 'en'] as const;
export type Language = (typeof LANGUAGES)[number];

/** The country whose dates, times and numbers go with each language; a language alone leaves it to the browser. */
const LOCALES: Readonly<Record<Language, string>> = { pl: 'pl-PL', en: 'en-US' };

/** Read by the back end, for the language of Keycloak's pages. */
const LANGUAGE_COOKIE = 'lang';

/** The language SnapTale is shown in. */
@Injectable({ providedIn: 'root' })
export class LanguageChoice {
  private readonly document = inject(DOCUMENT);
  private readonly translate = inject(TranslateService);
  private readonly loader = inject(TranslateLoader);
  private readonly preferences = inject(KeycloakPreferences);
  private readonly account = inject(KeycloakAccount);
  private readonly session = inject(Session);
  private readonly language = signal<Language>('pl');

  readonly current = this.language.asReadonly();

  /** The language with its country, for dates, times, numbers and the first day of the week. */
  readonly locale = computed(() => LOCALES[this.language()]);

  /** Shows the language last chosen here or on Keycloak's pages, else the browser's, else Polish. */
  start(): Observable<void> {
    const candidates = [this.preferences.language(), readCookie(LANGUAGE_COOKIE), this.translate.getBrowserLang()];
    return this.show(candidates.map(known).find(language => language !== undefined) ?? 'pl');
  }

  /** Changes the language, here and on Keycloak's pages. */
  choose(language: Language): Observable<void> {
    return this.show(language).pipe(
      tap(() => {
        this.preferences.shareLanguage(language);
        if (this.session.signedIn()) {
          this.account.keepLanguage(language).subscribe();
        }
      }),
    );
  }

  /** Loads the texts anew, after one of them was changed. */
  reload(): Observable<void> {
    const language = this.language();
    return this.loader.getTranslation(language).pipe(
      map(texts => {
        // Not `reloadLang`, which drops the texts first, so the page would show its keys until the new ones came.
        this.translate.setTranslation(language, texts);
        const others = this.translate.getLangs().filter(other => other !== language);
        others.forEach(other => this.translate.resetLang(other));
      }),
    );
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
