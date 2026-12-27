# SnapTale — front-end

An Angular application, served by nginx. It holds no token: sign-in and the session belong to the back-end
([Authentication](../docs/authentication.md)).

## Layout

| Path                    | Holds                                                                                             |
|-------------------------|---------------------------------------------------------------------------------------------------|
| `src/app/feed`          | the videos of everyone, and of the people followed, one at a time                                 |
| `src/app/post`          | one video with its comments                                                                       |
| `src/app/profile`       | a person's page, the people they follow and those who follow them, and the form to edit it        |
| `src/app/search`        | people and videos by name                                                                         |
| `src/app/upload`        | sending a video                                                                                   |
| `src/app/legal`         | the terms of use and the privacy policy                                                           |
| `src/app/translations`  | the texts of the interface, for an administrator to edit                                          |
| `src/app/layout`        | the side bar, the top bar, the tab bar of a phone and their menus                                 |
| `src/app/shared`        | what more than one page uses: the player, the comments, the lists, following and sharing          |
| `src/app/core`          | the session, the texts, the errors and the page's title                                           |
| `src/app/core/keycloak` | Keycloak's pages: the shared language and theme, the account actions; only `index.ts` is imported |
| `nginx`                 | the server of the image: the application, its security headers and the way to the back-end        |

The components, the colors and the light and dark themes come from Vertyll UI; `src/styles.css` sets only the violet of
the logo.

## Lists

Every list of the back-end comes a part at a time, and `CursorList` in `shared/cursor-list.ts` holds the parts loaded so
far and follows the link to the next one that comes with each. `<app-more>` stands at the end of a list and asks for the
next part as it comes into view; until the first part is there it shows what is put inside it, such as skeletons.

The feed loads anew when it is pulled down from its top, by a finger or a wheel, by the button beside it, by the key
`r`, and when the link of the open page is pressed again.

## Text

Every label and every error is a key of the back-end's catalog
([Errors and translations](../docs/architecture.md#errors-and-translations)), which ngx-translate loads and
`IcuMessageCompiler` formats: `'key' | translate: args` for a label, `ErrorMessages.show(error)` for a failed call, and
`fieldMessagesOf(error)` next to a form's input. The language is kept in the `lang` cookie, which the back-end also
passes to Keycloak.

Texts are fetched when the application starts and when the language changes. A key without a text in the language shown
is shown as the key, and `ReportingMissingTranslationHandler` logs it as a warning in the console, once; an
administrator fills it in ([Translation catalog](../backend/docs/mechanisms/translation-catalog.md)).

The language is `pl` or `en`. Dates, times and numbers are written by the browser's `Intl`, which needs the country too,
so `LanguageChoice.locale` gives it `pl-PL` or `en-US`; the names of days and months and the first day of the week come
from there, not from the catalog.

The components of Vertyll UI have no words of their own. A text that is the same wherever a component stands, such as
the name of the button that closes a dialog, is given once for each kind of component, with the `provideUi…Texts`
functions in `src/app/core/ui-texts.ts`, from the catalog and as a signal, so it follows the language. A single
component may still be given its own through its input.

## Running it

Start the infrastructure and the back-end first ([Development Setup](../docs/development-setup.md)), then:

```bash
pnpm install
pnpm start
```

The application is at `http://localhost:4200`. `proxy.conf.json` passes the back-end's paths on to
`http://localhost:8080`.

## Checks

```bash
pnpm run format
pnpm run lint
pnpm run test
```

## Production

The image listens on 8080 and needs `BACKEND_INTERNAL_URL`, the address nginx reaches the back-end at; without it the
container does not start. Building it takes a build secret `npmrc` that lets pnpm read the component library:

```bash
docker build --secret id=npmrc,src=$HOME/.npmrc -t snaptale-frontend .
```

## Security headers

[`nginx/security-headers.conf`](nginx/security-headers.conf) holds the headers of every page. The policy in
`Content-Security-Policy` carries a nonce, new for every request, which nginx also writes into `index.html` for Angular
to put on the scripts and style elements it adds. With `'strict-dynamic'` only those scripts and the chunks they load
run, and no other inline script, style element or style attribute applies.
