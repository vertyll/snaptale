# Architecture

## Two applications

```mermaid
flowchart LR
    browser([Browser])
    front["frontend<br/>nginx, Angular"]
    back["backend<br/>Spring Boot"]
    kc[Keycloak]
    redis[("Redis<br/>sessions")]
    mysql[(MySQL)]
    media[("Media directory<br/>videos, avatars")]

    browser -- "__Host-SNAPTALE_SESSION cookie" --> front
    front -- "/api, /oauth2, /media forwarded" --> back
    back -- "sign-in, refresh, token keys" --> kc
    back --> redis
    back --> mysql
    back --> media
```

| Application                                     | What it is                                                               |
|-------------------------------------------------|--------------------------------------------------------------------------|
| `frontend` ([front-end](../frontend/README.md)) | an Angular application, and nginx, which serves it and passes the API on |
| `backend` ([back-end](../backend/README.md))    | a Spring Boot API over MySQL and Redis                                   |

The browser talks only to the front-end's nginx, which forwards `/api/*`, `/oauth2/*`, `/login/oauth2/*` and `/media/*`
to the back-end; `/api` ends at nginx, so `/api/posts` reaches the back-end as `/posts`. The back-end's cookies are
therefore set on the front-end's address and every API call is same-origin.

## Errors and translations

The back-end answers every refusal with a message key, and the front-end renders it from the back-end's catalog: [Error
responses](mechanisms/error-responses.md). The catalog holds every label too, and an administrator edits it:
[Translation catalog](../backend/docs/mechanisms/translation-catalog.md).
