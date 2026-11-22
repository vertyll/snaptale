# CSRF

Why a forged request from another site cannot act with the user's session cookie.

The session is a cookie, so every unsafe request needs the CSRF token: the back-end sets it in the `__Host-XSRF-TOKEN`
cookie and the front-end sends it back in `X-XSRF-TOKEN`. A request carrying `Authorization` is exempt, because no
cookie is involved.

The cookie is readable by scripts, so the front-end can repeat it, and is `Secure`, `SameSite=Lax`, `Path=/` and without
`Domain` wherever `server.servlet.session.cookie.secure` is on, as it takes its `Secure` from the session cookie. The
`__Host-` prefix makes the browser accept the cookie only from this host, so a sibling host under the same parent domain
cannot plant a token of its own. The local profile runs on plain HTTP, turns that setting off and names it `XSRF-TOKEN`,
as the prefix requires `Secure`. The front-end reads the name from its public runtime configuration, `csrfCookie` in
`nuxt.config.ts`, which `NUXT_PUBLIC_CSRF_COOKIE=XSRF-TOKEN` overrides in `.env.development` and in the local Compose
file.
