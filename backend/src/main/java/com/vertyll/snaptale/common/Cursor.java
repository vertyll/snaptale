package com.vertyll.snaptale.common;

import java.time.Instant;

/**
 * Where the next part of a list read from the newest starts: after the entry made at this time with this id.
 *
 * <p>
 * Unlike the number of a page it does not move when something newer comes, so nothing repeats and nothing is skipped.
 * A client gets it sealed by {@link CursorSeal}, inside a link that it follows as it is.
 */
public record Cursor(Instant createdAt, long id) {

    /** Before every entry, for the first part of a list. */
    public static final Cursor START = new Cursor(Instant.parse("9999-01-01T00:00:00Z"), Long.MAX_VALUE);
}
