package com.vertyll.snaptale.common;

import java.util.List;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * A part of a list.
 *
 * @param next
 *     where the part after this one starts, sent as a link to it; left out when this is the last
 */
public record CursorPage<T>(List<T> items, @JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Cursor next) {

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
        return new CursorPage<>(view.apply(shown), cursorOf.apply(shown.getLast()));
    }
}
