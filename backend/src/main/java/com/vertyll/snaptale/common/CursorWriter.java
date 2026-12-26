package com.vertyll.snaptale.common;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.boot.jackson.JacksonComponent;

import lombok.RequiredArgsConstructor;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

/** Writes a cursor sealed for the list the request asks for. */
@JacksonComponent
@RequiredArgsConstructor
class CursorWriter extends ValueSerializer<Cursor> {

    private final CursorSeal seal;
    private final HttpServletRequest request;

    @Override
    public void serialize(Cursor cursor, JsonGenerator generator, SerializationContext context) {
        generator.writeString(seal.seal(cursor, request));
    }
}
