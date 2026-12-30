<p align="center">
    <img alt="" src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white">
    <img alt="" src="https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white">
    <img alt="" src="https://img.shields.io/badge/Angular-DD0031?style=for-the-badge&logo=angular&logoColor=white">
    <img alt="" src="https://img.shields.io/badge/TypeScript-3178C6?style=for-the-badge&logo=typescript&logoColor=white">
    <img alt="" src="https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white">
    <img alt="" src="https://img.shields.io/badge/Redis-DC382D?style=for-the-badge&logo=redis&logoColor=white">
    <img alt="" src="https://img.shields.io/badge/Keycloak-00b8e3?style=for-the-badge&logo=keycloak&logoColor=4D4D4D">
    <img alt="" src="https://img.shields.io/badge/Apache_Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white">
</p>

# Snaptale

## Project Assumptions

Short video sharing application.

## Link: <https://snaptale.vertyll.dev>

## Technology Stack

### Back-end

- Spring Boot.
- Java.
- Maven.
- MySQL.
- Redis.
- Flyway.
- JUnit.
- Testcontainers.
- Lombok.
- Spring Security.
- Spring Data JPA.
- Spring Web.
- OpenAPI (Swagger).
- Spring Session (Redis).
- Spring Mail.

### Front-end

- Angular.
- TypeScript.
- Vertyll UI, a component library.
- Vitest.
- nginx.

### Authentication

- **Identity provider**: Keycloak (realm `snaptale`); the application never sees a password.
- **Pattern**: BFF with Spring Security's OAuth2 client; the browser holds only a session cookie.
- **Session store**: Redis (Spring Session).
- **JWT**: verified on every request; a client without a browser calls the API with a Bearer token.
- **Details**: [Authentication](docs/authentication.md).

### Core back-end

- Maven build system.
- The application has an exception handling mechanism (RFC 9457 problem details with message codes).
- The application has a logging mechanism.
- The application has separate environments for local and prod.
- The application has a dedicated configuration file.
- The application has Flyway database migration mechanism.
- The application has ICU messages in Polish and English.
- And many other features that can be found in the application code.

### Core front-end

- nginx serves the application and passes `/api`, without the prefix, `/media` and the sign-in endpoints on to the
  back-end.
- Lists load a part at a time as they are scrolled.
- Light and dark, for a phone and a desktop.
- Polish and English.
- And many other features that can be found in the application code.

### Other

- Docker for development environment.
- PMD for static code analysis.
- Spectral for linting the OpenAPI description.
- SpotBugs for static code analysis.
- JSpecify for null-safety annotations.
- NullAway for null-safety checks.
- Error Prone for static code analysis.
- Spotless for code formatting.
- ESLint and Prettier for the front-end.

## Documentation

- [Contents](CONTENTS.md) – every document in the repository, the module it belongs to, and what it covers.
- [Glossary](GLOSSARY.md) – every term the docs use, and where it is explained.
- [Standards](STANDARDS.md) – the RFCs and specifications the code implements or depends on.

## Preview Screenshots

### Web view

<img src="screenshots/web/feed.png" alt="The feed of videos" width="800">

<img src="screenshots/web/profile.png" alt="The profile of a person, with the videos" width="800">

<img src="screenshots/web/search.png" alt="The search for people and videos" width="800">

<img src="screenshots/web/upload.png" alt="The upload of a video" width="800">

<img src="screenshots/web/translations.png" alt="The translations" width="800">

### Mobile view

| Feed                                                                      | Profile                                                                         | Search                                                                        | Upload                                                                        |
|---------------------------------------------------------------------------|---------------------------------------------------------------------------------|-------------------------------------------------------------------------------|-------------------------------------------------------------------------------|
| <img src="screenshots/mobile/feed.png" alt="Feed on a phone" width="170"> | <img src="screenshots/mobile/profile.png" alt="Profile on a phone" width="170"> | <img src="screenshots/mobile/search.png" alt="Search on a phone" width="170"> | <img src="screenshots/mobile/upload.png" alt="Upload on a phone" width="170"> |
