package com.vertyll.snaptale.keycloak;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 * Whether the caller set up a second factor, and the credential the account menu's turn-off button names to Keycloak.
 */
@RestController
@Tag(name = "Second factor", description = "The second factor of the signed-in person")
@RequestMapping("/me/second-factor")
@RequiredArgsConstructor
class SecondFactorController {

    private final KeycloakAccount account;

    @GetMapping
    @Operation(summary = "Say whether the second factor is on")
    SecondFactorResponse secondFactor(Authentication authentication) {
        if (!(authentication.getCredentials() instanceof Jwt accessToken)) {
            throw new IllegalStateException("An API request is authorized by an access token");
        }
        return account.secondFactor(accessToken)
            .map(SecondFactorResponse::enabled)
            .orElseGet(SecondFactorResponse::disabled);
    }

    record SecondFactorResponse(boolean enabled, @Nullable Credential credential) {

        static SecondFactorResponse enabled(String credentialId) {
            return new SecondFactorResponse(true, new Credential(credentialId));
        }

        static SecondFactorResponse disabled() {
            return new SecondFactorResponse(false, null);
        }
    }

    /** The credential that Keycloak's {@code delete_credential} action removes. */
    record Credential(String id) {
    }
}
