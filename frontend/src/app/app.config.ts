import { provideHttpClient, withInterceptors, withXhr, withXsrfConfiguration } from '@angular/common/http';
import { ApplicationConfig, inject, provideAppInitializer, provideBrowserGlobalErrorListeners } from '@angular/core';
import {
  provideRouter,
  TitleStrategy,
  withComponentInputBinding,
  withInMemoryScrolling,
  withRouterConfig,
} from '@angular/router';
import { provideNgIconsConfig, withContentSecurityPolicy } from '@ng-icons/core';
import {
  provideMissingTranslationHandler,
  provideTranslateCompiler,
  provideTranslateLoader,
  provideTranslateService,
} from '@ngx-translate/core';
import { provideUiLocale } from '@vertyll/ui/utilities';
import { forkJoin } from 'rxjs';
import { routes } from './app.routes';
import { CatalogueLoader } from './core/i18n/catalogue-loader';
import { IcuMessageCompiler } from './core/i18n/icu-message-compiler';
import { LanguageChoice } from './core/i18n/language-choice';
import { ReportingMissingTranslationHandler } from './core/i18n/reporting-missing-translation-handler';
import { KeycloakPreferences } from './core/keycloak';
import { PageTitle } from './core/page-title';
import { csrfCookieName } from './core/session/csrf-cookie';
import { Session } from './core/session/session';
import { sessionInterceptor } from './core/session/session-interceptor';
import { uiTexts } from './core/ui-texts';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    // Fetch, the default, does not say how much of a video has been sent.
    provideHttpClient(
      withXhr(),
      withXsrfConfiguration({ cookieName: csrfCookieName(location.protocol), headerName: 'X-XSRF-TOKEN' }),
      withInterceptors([sessionInterceptor]),
    ),
    provideRouter(
      routes,
      withComponentInputBinding(),
      withInMemoryScrolling({ scrollPositionRestoration: 'enabled' }),
      // The link of the page pressed on the page itself is heard, and refreshes a feed.
      withRouterConfig({ onSameUrlNavigation: 'reload' }),
    ),
    { provide: TitleStrategy, useExisting: PageTitle },
    provideTranslateService(),
    provideTranslateLoader(CatalogueLoader),
    provideTranslateCompiler(IcuMessageCompiler),
    provideMissingTranslationHandler(ReportingMissingTranslationHandler),
    // The texts and who is signed in, before the first page shows. `/api/me` brings the CSRF cookie too.
    provideAppInitializer(() => {
      inject(KeycloakPreferences).start();
      return forkJoin([inject(LanguageChoice).start(), inject(Session).load()]);
    }),
    provideUiLocale(() => inject(LanguageChoice).current),
    uiTexts,
    // Icons apply their SVG style through the DOM, as the Content Security Policy refuses style attributes.
    provideNgIconsConfig({}, withContentSecurityPolicy()),
  ],
};
