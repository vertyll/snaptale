package com.vertyll.snaptale.keycloak;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vertyll.snaptale.common.Language;
import com.vertyll.snaptale.common.MessageKeys;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 * Stores the language chosen in SnapTale on the caller's Keycloak account, which Keycloak's pages show a signed-in
 * person in, so they open in SnapTale's language however the person reaches them.
 */
@RestController
@Tag(name = "Account language", description = "The language of the pages of the sign-in")
@RequestMapping("/me/language")
@RequiredArgsConstructor
class AccountLanguageController {

    private final KeycloakAccount account;

    @PutMapping
    @Operation(summary = "Keep the language of the pages of the sign-in")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void keepLanguage(Authentication authentication, @Valid @RequestBody LanguageRequest request) {
        if (!(authentication.getCredentials() instanceof Jwt accessToken)) {
            throw new IllegalStateException("An API request is authorized by an access token");
        }
        account.keepLanguage(accessToken, request.language());
    }

    record LanguageRequest(@NotNull(message = MessageKeys.REQUIRED) Language language) {
    }
}
