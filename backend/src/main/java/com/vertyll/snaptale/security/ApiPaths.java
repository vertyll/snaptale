package com.vertyll.snaptale.security;

import java.util.Arrays;

import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

/** The resources of the API. A path that is not among them is refused, so a new one is closed until it is added. */
final class ApiPaths {

    static final String[] PATTERNS = {
        "/admin/**",
        "/auth/**",
        "/me/**",
        "/posts/**",
        "/translations/**",
        "/users/**"
    };

    private ApiPaths() {
    }

    static RequestMatcher matcher() {
        PathPatternRequestMatcher.Builder paths = PathPatternRequestMatcher.withDefaults();
        return new OrRequestMatcher(Arrays.stream(PATTERNS).<RequestMatcher>map(paths::matcher).toList());
    }
}
