package com.vertyll.snaptale.security;

import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpMethod;
import org.springframework.http.server.PathContainer;
import org.springframework.web.util.pattern.PathPatternParser;

/** What the endpoints ask for: which anyone may read, and which only an administrator may use. */
public final class EndpointPermissions {

    static final String ADMIN = "/admin/**";

    static final String[] PUBLIC_READ = {
        "/me",
        "/translations/*",
        "/posts",
        "/posts/*",
        "/posts/*/comments",
        "/users",
        "/users/*",
        "/users/*/followers",
        "/users/*/following",
        "/users/*/posts",
        "/media/**"
    };

    /** Outside the API: the health of the application, its description and its error page. */
    static final String[] UNPROTECTED = {
        "/actuator/health",
        "/actuator/health/**",
        "/v3/api-docs/**",
        "/swagger-ui/**",
        "/swagger-ui.html",
        "/error"
    };

    /** Asks for a signed-in person and no role of theirs, in the words of the Zalando guidelines. */
    private static final String ANYONE_SIGNED_IN = "uid";

    private EndpointPermissions() {
    }

    /** What an endpoint of the API asks for, any one of them; none when anyone may call it. */
    public static List<String> of(HttpMethod method, String path) {
        if (matches(ADMIN, path)) {
            return List.of(Roles.ADMIN);
        }
        boolean open =
                HttpMethod.GET.equals(method) && Arrays.stream(PUBLIC_READ).anyMatch(rule -> matches(rule, path));
        return open ? List.of() : List.of(ANYONE_SIGNED_IN);
    }

    private static boolean matches(String rule, String path) {
        return PathPatternParser.defaultInstance.parse(rule).matches(PathContainer.parsePath(path));
    }
}
