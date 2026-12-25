package com.vertyll.snaptale;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

@TestConfiguration(proxyBeanMethods = false)
public class TestAccessTokens {

    public static final String REJECTED = "rejected-access-token";

    private static final String ACCESS_TOKEN = "access-token-";
    private static final String ADMINISTRATOR = "administrator-";

    public static String of(String keycloakId) {
        return ACCESS_TOKEN + keycloakId;
    }

    public static String ofAdministrator(String keycloakId) {
        return ACCESS_TOKEN + ADMINISTRATOR + keycloakId;
    }

    @Bean
    @Primary
    JwtDecoder testAccessTokenDecoder() {
        return token -> {
            if (!token.startsWith(ACCESS_TOKEN)) {
                throw new BadJwtException("Unknown test token");
            }
            Instant now = Instant.now();
            String holder = token.substring(ACCESS_TOKEN.length());
            boolean administrator = holder.startsWith(ADMINISTRATOR);
            String keycloakId = administrator ? holder.substring(ADMINISTRATOR.length()) : holder;
            return Jwt.withTokenValue(token)
                .header("alg", "none")
                .subject(keycloakId)
                .claim("email", keycloakId + "@example.com")
                .claim("preferred_username", keycloakId)
                .claim("realm_access", Map.of("roles", administrator ? List.of("ADMIN") : List.of()))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(300))
                .build();
        };
    }
}
