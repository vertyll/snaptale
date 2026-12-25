# Development Setup

snaptale Prerequisites

- Docker or Podman, with Compose
- JDK 25
- Node.js and pnpm
- A GitHub token with `read:packages`, as the front-end's component library is a private package:
  `npm login --scope=@vertyll --registry=https://npm.pkg.github.com` keeps it in `~/.npmrc`

snaptale Start the infrastructure

```bash
docker compose -f docker-compose.local.yml up -d
```

Every `docker compose` command here works verbatim as `podman compose`.

| Service      | Address                                     | Purpose                                         |
|--------------|---------------------------------------------|-------------------------------------------------|
| MySQL        | `localhost:3306` (`root` / `root`)          | the `snaptale` database                         |
| Redis        | `localhost:6379`                            | sessions and the shared refresh lock            |
| Keycloak     | `http://localhost:9000` (`admin` / `admin`) | realm `snaptale`, imported on start             |
| MailDev      | `http://localhost:1080`                     | catches Keycloak's verification and reset mails |
| RedisInsight | `http://localhost:5540`                     | browsing the sessions in Redis                  |

The realm comes with one account, an administrator, who edits the texts of the interface:

| Account                | Password   | Role    |
|------------------------|------------|---------|
| `admin@snaptale.local` | `snaptale` | `ADMIN` |

For any other account sign up through the application, and confirm the address from the mail MailDev catches.

> [!NOTE]
>
> The realm lives in the `keycloak-data` volume, so a change to `keycloak/realm-export.json` only takes effect after
> `docker compose -f docker-compose.local.yml down -v`.

snaptale Run the applications

Start the back-end, then the front-end; each README says how, and lists its checks and production settings:
[back-end](../backend/README.md), [front-end](../frontend/README.md). The application is at `http://localhost:4200`.

snaptale Everything in containers

The `app` profile adds the back-end and the front-end to the compose file; the front-end's build reads the token from
`~/.npmrc`:

```bash
docker compose -f docker-compose.local.yml --profile app up -d --build
```

snaptale Documentation checks

The Markdown is formatted and linted with [markright](https://github.com/vertyll/markright), at the version the
[Docs workflow](../.github/workflows/docs.yml) pins. Install that version, from an archive of its
[release](https://github.com/vertyll/markright/releases) or with `cargo install --locked markright@VERSION`, then run:

```bash
markright fmt
markright check
```

`fmt` rewrites what it can; `check` reports the rest and fails on any issue, as the workflow does on every push and
pull request, and `check --fix` does both in one run. [`.markright.toml`](../.markright.toml) chooses the formatters
and linters and what each one skips.
