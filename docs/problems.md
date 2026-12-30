# Problems

The kinds of problem the API answers with. The `type` of a problem document (RFC 9457) is the address of its section
here, its `title` is the heading, and its `code` is the key of the text a client shows: [Error
responses](mechanisms/error-responses.md).

A refusal that says no more than its status, such as a path that leads nowhere or a missing permission, has no
section: its type is `about:blank`, and the status says it all.

An address here is part of the API: a heading is never changed once released.

## Comment not found

**Status 404**, code `errors.comment.notFound`. There is no such comment under the post, or there is none any more.
Read the comments of the post again and use an identifier from there.

## Comment not owner

**Status 403**, code `errors.comment.notOwner`. Only the author of a comment or of the post it stands under may remove
it. Nothing to correct in the request.

## Duplicate entry

**Status 409**, code `errors.duplicateEntry`. An entry with the same unique value exists already. Change that value,
or use the entry there is.

## Follow self

**Status 400**, code `errors.follow.self`. A person cannot follow themselves. Follow somebody else.

## Invalid form

**Status 400**, code `errors.invalidForm`. Fields of the request are not valid; `errors` names each with the key of
its text. Correct those fields and send the request again.

## Media crop invalid

**Status 400**, code `errors.media.cropInvalid`. The area to keep reaches beyond the picture. Choose an area within
it.

## Media image required

**Status 400**, code `errors.media.imageRequired`. The request has no picture. Send one.

## Media image too large

**Status 400**, code `errors.media.imageTooLarge`. The picture is larger than `maxMegabytes` in the arguments. Send a
smaller one.

## Media image unsupported

**Status 400**, code `errors.media.imageUnsupported`. The picture is not a readable JPEG or PNG file. Convert it to
one of those formats.

## Media video required

**Status 400**, code `errors.media.videoRequired`. The post has no video. Send one in the part `video`.

## Media video too large

**Status 400**, code `errors.media.videoTooLarge`. The video is larger than `maxMegabytes` in the arguments. Send a
smaller one.

## Media video unsupported

**Status 400**, code `errors.media.videoUnsupported`. The video is not an MP4 file, whatever its name says. Convert it
to MP4.

## Post not found

**Status 404**, code `errors.post.notFound`. There is no such post, or there is none any more. Read the list of posts
again and use an identifier from there.

## Post not owner

**Status 403**, code `errors.post.notOwner`. The post is of somebody else, and only its author may remove it. Nothing
to correct in the request.

## Translation empty message

**Status 400**, code `errors.translation.emptyMessage`. The text for a language, `language` in the arguments, is
empty. Send a text, or remove the change to return to the default one.

## Translation import invalid file

**Status 400**, code `errors.translation.import.invalidFile`. The file cannot be read as an XLSX workbook. Export the
texts, change them in that file and send it.

## Translation import invalid header

**Status 400**, code `errors.translation.import.invalidHeader`. The first row of the sheet does not name the columns
in `expected` of the arguments. Keep the first row of the export as it is.

## Translation import rejected

**Status 400**, code `errors.translation.import.rejected`. The spreadsheet has errors, listed row by row, and nothing
was imported. Correct the rows and send the file again.

## Translation invalid message

**Status 400**, code `errors.translation.invalidMessage`. The text is not a valid ICU message. Correct its syntax,
such as an unclosed brace.

## Translation language not found

**Status 404**, code `errors.translation.languageNotFound`. The application is not translated into this language. Use
one of the languages the catalog is served in.

## Translation locked

**Status 409**, code `errors.translation.locked`. The text is one that cannot be changed. Leave it as it is.

## Translation not found

**Status 404**, code `errors.translation.notFound`. There is no such text in the catalog, or there is none any more.
Read the catalog again and use an identifier from there.

## Translation plural forms

**Status 400**, code `errors.translation.pluralForms`. A plural in the text lacks a form its language needs; `forms`
in the arguments names them all. Add the missing forms.

## Translation unknown placeholders

**Status 400**, code `errors.translation.unknownPlaceholders`. The text uses arguments its message is not given;
`placeholders` in the arguments names them. Use only the arguments of the default text.

## Upload too large

**Status 413**, code `errors.uploadTooLarge`. The request is larger than the server takes. Send a smaller file.

## User not found

**Status 404**, code `errors.user.notFound`. There is no such person, or there is none any more. Read the list the
person came from again and use an identifier from there.
