package com.vertyll.snaptale.common;

import java.util.List;

/** A whole list, under the same name as in {@link CursorPage}, so that it can be paged without breaking a client. */
public record ListResponse<T>(List<T> items) {

    public ListResponse {
        items = List.copyOf(items);
    }
}
