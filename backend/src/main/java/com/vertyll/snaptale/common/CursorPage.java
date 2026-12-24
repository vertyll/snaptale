package com.vertyll.snaptale.common;

import java.util.List;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

/**
 * A part of a list.
 *
 * @param next
 *     the cursor of the part after this one, or {@code null} when this is the last
 */
public record CursorPage<T>(List<T> items, @Nullable String next) {

    /** How many entries to read for a page of this size: one more says whether another page follows. */
    public static int read(int size) {
        return size + 1;
    }

    /**
     * Makes a page of the entries read.
     *
     * @param cursorOf
     *     where an entry stands in the list
     * @param view
     *     turns the entries of the page into what the client gets, all at once, so that it can load what they
     *     need in one query
     */
    public static <E, T> CursorPage<T> of(
        List<E> read,
        int size,
        Function<E, Cursor> cursorOf,
        Function<List<E>, List<T>> view
    ) {
        if (read.size() <= size) {
            return new CursorPage<>(view.apply(read), null);
        }
        List<E> shown = read.subList(0, size);
        return new CursorPage<>(view.apply(shown), cursorOf.apply(shown.getLast()).asText());
    }
}
