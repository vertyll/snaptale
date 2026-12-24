# Error responses

What the back-end answers when it refuses a request, and how the front-end turns that into text.

The back-end never sends a sentence a person reads. Every refusal is an RFC 9457 problem document
(`application/problem+json`, `common/ApiExceptionHandler`):

| Field    | Holds                                                                                      |
|----------|--------------------------------------------------------------------------------------------|
| `status` | the HTTP status                                                                            |
| `code`   | a key of the message catalog; a refusal Spring raises itself gets `errors.status.{status}` |
| `args`   | the ICU arguments for that key                                                             |
| `errors` | in a validation error, one `{ code, args }` per invalid field                              |

A refusal of the security filter chain, which no controller sees, is the same document, `errors.status.401` or
`errors.status.403` (`security/ProblemSecurityHandlers`). A request that came with a bearer token also gets the
challenge RFC 6750 asks for, `WWW-Authenticate: Bearer` with `error="invalid_token"` or `error="insufficient_scope"`;
a browser's session cookie has no scheme to challenge for, so its refusals carry none.

The catalog is the back-end's: it ships in `backend/src/main/resources/messages` (`pl.json`, `en.json`, ICU
MessageFormat) and `GET /api/messages?lang=pl|en` serves it with an `ETag`, so a browser asks each time whether it has
changed. It is not editable at runtime.

The front-end renders it. `CatalogueLoader` loads the catalog for the language in the `lang` cookie, and
`IcuMessageCompiler` formats a key with its arguments. In `core/errors/api-error.ts`, `messageOf(error)` is the
problem's `{ code, args }`, and `fieldMessagesOf(error)` has the message for each input. An answer without a problem
document becomes `errors.status.413` or `errors.status.503` by its status, and `errors.unknown` otherwise. The same
catalog holds every label, so a new error or a new label is a new key in both
files, never a sentence in the code.
