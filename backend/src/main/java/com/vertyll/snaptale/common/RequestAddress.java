package com.vertyll.snaptale.common;

import java.net.URI;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.UriUtils;

import lombok.RequiredArgsConstructor;

/**
 * The whole address of the request, as its client reaches it. The application knows it from its configuration: the
 * proxy in front of it takes a part of the path away, and the {@code Host} header says what the client likes.
 */
@Component
@RequiredArgsConstructor
public class RequestAddress {

    private final PagingProperties properties;
    private final HttpServletRequest request;

    /** The address of what was added to the list the request was sent to. */
    public URI of(Object id) {
        return withoutQuery().path("/")
            .path(UriUtils.encodePathSegment(id.toString(), StandardCharsets.UTF_8))
            .build(true)
            .toUri();
    }

    UriComponentsBuilder withoutQuery() {
        return UriComponentsBuilder.fromUriString(properties.publicUrl()).path(request.getRequestURI());
    }
}
