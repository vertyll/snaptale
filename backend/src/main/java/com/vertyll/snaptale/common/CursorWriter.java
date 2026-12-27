package com.vertyll.snaptale.common;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.boot.jackson.JacksonComponent;
import org.springframework.web.util.UriComponentsBuilder;

import lombok.RequiredArgsConstructor;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

/** Writes a cursor as the whole address of the list the request asks for, going on from there. */
@JacksonComponent
@RequiredArgsConstructor
class CursorWriter extends ValueSerializer<Cursor> {

    private static final String CURSOR = "cursor";

    private final CursorSeal seal;
    private final PagingProperties properties;
    private final HttpServletRequest request;

    @Override
    public void serialize(Cursor cursor, JsonGenerator generator, SerializationContext context) {
        String address = UriComponentsBuilder.fromUriString(properties.publicUrl())
            .path(request.getRequestURI())
            .query(request.getQueryString())
            .replaceQueryParam(CURSOR, seal.seal(cursor, request))
            .build()
            .toUriString();
        generator.writeString(address);
    }
}
