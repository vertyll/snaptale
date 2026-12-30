# SnapTale — back-end

A Spring Boot API over MySQL and Redis. It signs users in and keeps their tokens
([Authentication](../docs/authentication.md)) and answers errors as message keys
([Errors and translations](../docs/architecture.md#errors-and-translations)).

## Layout

| Package       | Holds                                                                                                                                       |
|---------------|---------------------------------------------------------------------------------------------------------------------------------------------|
| `post`        | videos, the feed, likes and comments                                                                                                        |
| `follow`      | who follows whom, and the people a person follows                                                                                           |
| `profile`     | people: search, public profiles, whom they follow and who follows them                                                                      |
| `user`        | the SnapTale account, the signed-in user and suggestions                                                                                    |
| `auth`        | linking a Keycloak identity to a SnapTale account                                                                                           |
| `security`    | sign-in, sessions and tokens                                                                                                                |
| `keycloak`    | Keycloak's pages and the account there: password, second factor, language; reached only through `KeycloakAccounts` and `KeycloakProperties` |
| `media`       | storing videos and avatars on disk and serving them                                                                                         |
| `translation` | the message catalog, its defaults, the edits of an administrator and the spreadsheet                                                        |
| `common`      | errors, validation limits and shared types                                                                                                  |
| `config`      | the clock and the settings of the mail server                                                                                               |

## Access

`security/SecurityConfig` decides by path: the public reads, listed in `EndpointPermissions`, are open to anyone,
`/admin/**` needs `ADMIN`, every other path of the API, listed in `ApiPaths`, needs a signed-in user, and anything else
is refused (`denyAll()`), so a new resource is closed until it is listed there.

## The shape of the API

- The paths stand at the root, without a version or an `/api` prefix; the front-end's nginx adds and removes the prefix.
- Fields and parameters are in `snake_case`, which Jackson makes of the names in the code
  (`spring.jackson.property-naming-strategy`); only the constants of an enumeration are in capitals.
- A field the API does not know is refused with `400` rather than passed over
  (`spring.jackson.deserialization.fail-on-unknown-properties`), so a misspelled name is found at once.
- An identifier is a string in JSON, which `common/Identifier` makes of the number in the code; a path whose identifier
  is no number answers `404`.
- What `POST` creates is named in `Location` by its whole address, which begins with the public one
  of the configuration: neither the prefix the proxy removed nor the `Host` header decides it.
- An action is a resource: a post is liked with `PUT /me/likes/{id}` and a person followed with
  `PUT /me/following/{id}`, and `DELETE` undoes either.
- `PATCH /me` takes a JSON Merge Patch, `application/merge-patch+json`, which `common/MergePatch` applies: a field left
  out stays, and `null` clears it.

## Lists

Every list goes on from a cursor rather than a page number, so nothing is shown twice or left out while others post:
`next` is the whole address of the part after this one, with the same search and limit, and is left out at the end;
`?limit=` asks for a smaller or a larger part, up to 50. The address begins with `application.paging.public-url`, which
is `/api` under `FRONTEND_URL`. `common/Cursor`, the `?cursor=` in it, is the time and the id of the last item sent, and
`common/CursorPage` the part. A client gets the cursor encrypted by `common/CursorSeal`, with the key in `CURSOR_KEY`,
and bound to the list it belongs to, so with another path or another `q` it answers `400`. A query reads one row more
than it sends, to know whether there is more, and an index begins with the columns it filters and orders by.

## Accounts

The SnapTale account holds what Keycloak does not: the profile, the videos, the follows. It lives in MySQL and is linked
to the Keycloak identifier. `UserAccounts.signIn` creates it at the first sign-in, or the first call with a bearer
token, taking the display name from Keycloak; afterwards the email follows Keycloak on every sign-in, while the name is
the user's own to change.

## Messages

Every text the interface shows, errors included, is a key of the catalog the back-end ships and serves, and an
administrator edits: [Translation catalog](docs/mechanisms/translation-catalog.md).

## Database

MySQL, migrated by Flyway (`backend/src/main/resources/db/migration`); Hibernate only validates the schema.

## Mechanisms

- [Media storage](docs/mechanisms/media-storage.md) – Where uploaded files are written, and how they reach the browser.
- [Token refresh](docs/mechanisms/token-refresh.md) – How the session keeps a valid access token without signing the
  user out when requests race.
- [Translation catalog](docs/mechanisms/translation-catalog.md) – Where the text behind every message key comes from,
  and how an administrator's edits survive a deployment.

## Running it

Start the infrastructure first ([Development Setup](../docs/development-setup.md)), then:

```bash
./mvnw spring-boot:run
```

The `local` profile is the default and points at the local containers; it listens on `http://localhost:8080`. Uploaded
videos and avatars go to `media/`.

## The description of the API

The API is described by OpenAPI from the code: the Swagger UI at `http://localhost:8080/swagger-ui.html` (local profile
only) lists every endpoint. `EndpointPermissions` says who may call an endpoint, both to `SecurityConfig` and to the
description, to which `OperationDescriptions` adds it with the problem document an endpoint refuses with. A list of
values that may grow is given as `examples` after the words "Extensible enum.", which `OpenEnumerations` does.

`ApiDescriptionIT` writes the description to `target/openapi/openapi.json`, and CI lints it with Spectral by the rules
in `config/spectral/ruleset.yaml`, most of which follow the Zalando guidelines. By hand, after the tests:

```bash
npx --yes @stoplight/spectral-cli@6.17.1 lint target/openapi/openapi.json --ruleset config/spectral/ruleset.yaml --fail-severity warn
```

## Checks

```bash
./mvnw spotless:apply   # format
./mvnw verify           # Spotless, PMD, SpotBugs and the tests
```

The tests start MySQL and Redis with Testcontainers, so Docker or Podman must be running. `TestcontainersConfiguration`
names the images, at the tags `docker-compose.local.yml` and the cluster run; a version change updates all three.

## Production

The `prod` profile, which takes its settings from the environment:

| Variable                                                                | Purpose                                                             |
|-------------------------------------------------------------------------|---------------------------------------------------------------------|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`                                  | MySQL                                                               |
| `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD`                            | Redis, over TLS                                                     |
| `TRUSTSTORE_PASSWORD`                                                   | the truststore at `/tls-store/truststore.p12`, for MySQL and Redis  |
| `KEYCLOAK_REALM_URL`, `KEYCLOAK_CLIENT_SECRET`                          | the realm and the confidential client                               |
| `FRONTEND_URL`                                                          | the front-end's public address, which the links in lists begin with |
| `MEDIA_DIRECTORY`                                                       | where videos and avatars are stored; a persistent volume            |
| `CURSOR_KEY`                                                            | the AES key that seals cursors: `openssl rand -base64 32`           |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM` | SMTP                                                                |
