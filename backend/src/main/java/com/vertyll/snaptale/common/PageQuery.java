package com.vertyll.snaptale.common;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Limit;

/**
 * The part of a list a client asks for: from where, none for the start, and how many entries at the most, none for as
 * many as the list gives by itself.
 */
public record PageQuery(
    @Nullable Cursor cursor,
    @Nullable @Positive(
        message = MessageKeys.INVALID_VALUE
    ) @Max(value = ValidationLimits.PAGE_MAX_SIZE, message = MessageKeys.INVALID_VALUE) Integer limit
) {

    public Cursor from() {
        return cursor == null ? Cursor.START : cursor;
    }

    public int size(int usual) {
        return limit == null ? usual : limit;
    }

    /** How many entries to read: one more than asked for says whether another page follows. */
    public Limit read(int usual) {
        return Limit.of(size(usual) + 1);
    }
}
