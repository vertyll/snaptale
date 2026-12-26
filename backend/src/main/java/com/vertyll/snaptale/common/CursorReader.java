package com.vertyll.snaptale.common;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

/** Opens the cursor of a request parameter, for the list the request asks for; an empty one is the start. */
@Component
@RequiredArgsConstructor
class CursorReader implements Converter<String, Cursor> {

    private final CursorSeal seal;
    private final HttpServletRequest request;

    @Override
    public Cursor convert(String text) {
        return text.isEmpty() ? Cursor.START : seal.open(text, request);
    }
}
