# Error responses

What the back-end answers when it refuses a request, and how the front-end turns that into text.

The back-end never sends a sentence a person reads. Every refusal is an RFC 9457 problem document
(`application/problem+json`, `common/ApiExceptionHandler`):

| Field    | Holds                                                                                                                              |
|----------|------------------------------------------------------------------------------------------------------------------------------------|
| `type`   | the address of what the kind of problem means, in [Problems](../problems.md); `about:blank`, or none, where the status says it all |
| `title`  | the name of that kind, or of the status                                                                                            |
| `status` | the HTTP status                                                                                                                    |
| `code`   | a key of the message catalog; a refusal Spring raises itself gets `errors.status.{status}`                                         |
| `args`   | the ICU arguments for that key                                                                                                     |
| `errors` | in a validation error, one `{ code, args }` per invalid field                                                                      |

A refusal of the security filter chain, which no controller sees, is the same document, `errors.status.401` or
`errors.status.403` (`security/ProblemSecurityHandlers`). A request that came with a bearer token also gets the
challenge RFC 6750 asks for, `WWW-Authenticate: Bearer` with `error="invalid_token"` or `error="insufficient_scope"`;
a browser's session cookie has no scheme to challenge for, so its refusals carry none.

The catalog is the back-end's, served by `GET /translations/{language}`, and an administrator can change its texts:
[Translation catalog](../../backend/docs/mechanisms/translation-catalog.md).

The front-end renders it. `CatalogueLoader` loads the catalog for the language in the `lang` cookie, and
`IcuMessageCompiler` formats a key with its arguments. In `core/errors/api-error.ts`, `messageOf(error)` is the
problem's `{ code, args }`, and `fieldMessagesOf(error)` has the message for each input. An answer without a problem
document becomes `errors.status.413` or `errors.status.503` by its status, and `errors.unknown` otherwise. The same
catalog holds every label, so a new error or a new label is a new key of the
catalog, never a sentence in the code.

## The id of a request

Every response, a refusal included, returns the id its request was followed by in `X-Flow-ID`, and every line logged for
the request has it, so whoever reports a fault can say which request it was. The id is the one the caller sent, if it is
1 to 128 letters, digits and `/`, `+`, `_`, `-` or `=`, and a new UUID otherwise. `FlowIdFilter` takes it before
every other filter, and `logging.pattern.correlation` prints it before the name of the logger.
