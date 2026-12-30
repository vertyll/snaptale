# Translation catalog

Where the text behind every message key comes from, and how an administrator's edits survive a deployment.

The catalog ships in `src/main/resources/i18n`, `pl.json` and `en.json`, as ICU MessageFormat: every label of the
interface and every error. At startup `TranslationSynchronizer` brings the `translation` table in line with them: new
keys are added, changed defaults adopted and keys the code no longer uses dropped.

An administrator can override any message on the translations page, `/admin/translations`. An override survives a
[new default](#outdated-overrides) until it is reset, and it is checked before it is stored: it must parse as ICU
MessageFormat and may use only [the parameters of its defaults](#parameters).

A plural must have every form its language has, `one`, `few`, `many` and `other` in Polish, `one` and `other` in
English, and no other, so a missing `many` or a misspelled `fwe` is refused; `other` alone is enough where the wording
does not depend on the number. The same rules hold for the shipped defaults, and an application with a broken one does
not start.
The edit form checks the same before it sends a text.

## One language is enough

The contract between the code and an administrator:

- the code owns the keys, and ships each with a text in at least one of the supported languages;
- a locked text must be there in every supported language, as nobody could fill in a missing one;
- an administrator gives the texts of the other supported languages, and may reword any that is not locked;
- a key or a language is added only in the code, never through the page or an import.

A key needs a text in one language only, and the application starts without the other. A new label is a new key in one
of the files. The catalog leaves the text out for a reader of the other language, who sees the key itself, such as
`common.save`, until an administrator fills it in on the translations page, which marks it and can list only the
missing ones. It is never taken from the other language: that would look finished, while a key shows what is missing. A
key with no text in any language is a mistake, and the application does not start.

Each language is on its own: a text filled in or changed in Polish does not stop the English one from following its
default at the next deployment. Each is also saved and given back its default on its own, with `PUT` and `DELETE` on
`/admin/translations/{key}/{language}`. The page gets the keys in `items`, each with its `translations`, one for
each language: the `text` shown, the `default_text`, whether it is `customized`, and the `overridden_default` of an
outdated one.

## Outdated overrides

An override keeps the default it was written against. When the code ships another one, the override still wins, but it
is outdated: it may say what is no longer true, such as "Delete the account" where the application now deactivates it.
The translations page shows the old default and the new one, and the administrator decides:

- to keep the override, by saving the same text again, which is then written against the new default;
- to take the new default, by giving the override up.

An override equal to its default is none, so a new default that says the same as the override ends it. A text filled in
where the language had no default is outdated once the code ships one. The page lists the missing, the outdated and the
customized texts, each kind by its own filter.

Overrides made before this was recorded count from the default they had at that moment, so they become outdated only
with the next change of it.

## Parameters

The code fills in the same parameters whatever the language, so those a text may use are those of the defaults of its
key, in all languages together. A text without a default of its own is therefore checked too.

| A text                          | Outcome                                                                                 |
|---------------------------------|-----------------------------------------------------------------------------------------|
| uses a parameter no default has | refused: nobody fills it in, and the reader would see `{limit}`                         |
| leaves a parameter out          | accepted: "Too short" is a correct sentence without `{min}`                             |
| is empty                        | refused with `errors.translation.emptyMessage`; an import leaves a missing text missing |

Whether a text without a parameter still says enough is for the person who writes it: no check can tell.

## Texts nobody edits

The terms of use, the privacy policy and the dates of both, the keys beginning with `legal.`, are locked: they change
only with the code, since their wording goes through a review and a date of its own. Nobody, an administrator included,
can override or reset them; the attempt is refused with `409`, an import that changes one is refused, and the page shows
them with a lock instead of the actions. A text locked after it was overridden goes back to its default at the next
startup. As nobody could fill one in, a test of the build fails when a locked text is missing in a language.

## Spreadsheet export and import

`GET /admin/translations/export` gives the whole catalog as an XLSX sheet, a row per key with the columns `key, pl,
en`, and `POST /admin/translations/imports` takes an edited copy back, in the field `file` of a multipart form.

The import takes all of the file or nothing. Every row is checked first, and when anything is wrong the answer is `400`
with `errors.translation.import.rejected`, whose `args` list every error at once, so the file is corrected once:

```json
{
  "count": 1,
  "rejections": [
    { "row": 57, "key": "common.save", "language": "pl", "code": "errors.translation.import.emptyMessage", "args": {} }
  ]
}
```

`row` is the number the spreadsheet shows, and `language` is `null` when the error concerns the whole row: a key that
does not exist, or one that is in the file twice. A text is checked by the rules above, and may not be longer than 2000
characters. A blank one is an error where the language has a default, and stands for a missing text where it has none,
so an administrator can also fill in the missing texts here. One left as the catalog has it is not checked, so an
exported file can always be imported, and one equal to its default removes the override. A key that is not in the file
keeps its texts.

The answer to an import that was taken counts the keys, `updated` and `unchanged`.

## Who reads it

The front-end loads one language from `GET /translations/{language}`, which is public, as the pages of a visitor
need their texts too. It answers `{ "language": "pl", "entries": { "common.save": "Zapisz" } }`, and carries an `ETag`
and `Cache-Control: no-cache`, so a browser asks each time whether the texts have changed, and gets an empty `304` when
they have not.

The texts come from the back-end, not from files of the front-end, so an administrator corrects one without a release.
The price is that nothing is shown while the back-end cannot be reached, and that a new label needs the back-end that
ships it before the front-end that uses it. `@angular/localize` could not do this: it writes the texts into the bundle
when it is built.

A new error is a new key and a value of `common/ErrorCode`, or a constant in `common/MessageKeys` when it is about a
field; a new label is a new key.

## The language of a request

The catalog's address names the language, and every other answer carries keys, so no answer depends on
`Accept-Language` and none needs `Vary`. The one thing the server words for a reader is Keycloak's pages, and a browser
opens those by itself, where a script cannot set a header, so the back-end takes their language from the `lang` cookie.
A front-end of another service, whose answers were worded by the server, would send `Accept-Language`, the header
RFC 9110 has for it, and not one of its own.

Languages are named by the BCP 47 tags `pl` and `en`, in the files, the address, `<html lang>` and Keycloak. A tag with
a country, `pl-PL` or `en-US`, is used only by the front-end, to write dates, times and numbers through `Intl`.
