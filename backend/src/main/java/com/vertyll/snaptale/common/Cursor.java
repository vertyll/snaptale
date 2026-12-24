package com.vertyll.snaptale.common;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

/**
 * Where the next part of a list read from the newest starts: after the entry made at this time with this id.
 *
 * <p>
 * Unlike the number of a page it does not move when something newer comes, so nothing repeats and nothing is skipped.
 * A client gets it as an opaque text and gives it back as it is.
 */
public record Cursor(Instant createdAt, long id) {

    /** Before every entry, for the first part of a list. */
    public static final Cursor START = new Cursor(Instant.parse("9999-01-01T00:00:00Z"), Long.MAX_VALUE);

    private static final char SEPARATOR = '|';

    /** Reads the text a client gives back, none for the start; Spring calls it for a request parameter of this type. */
    public static Cursor valueOf(String text) {
        if (text.isEmpty()) {
            return START;
        }
        String decoded = new String(Base64.getUrlDecoder().decode(text), StandardCharsets.UTF_8);
        int separator = decoded.indexOf(SEPARATOR);
        if (separator < 0) {
            throw new IllegalArgumentException("Not a cursor");
        }
        return new Cursor(
            Instant.parse(decoded.substring(0, separator)),
            Long.parseLong(decoded.substring(separator + 1))
        );
    }

    String asText() {
        byte[] bytes = (createdAt.toString() + SEPARATOR + id).getBytes(StandardCharsets.UTF_8);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
