package com.vertyll.snaptale.security;

import java.util.List;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.web.servlet.MockMvc;

import com.vertyll.snaptale.IntegrationTest;
import com.vertyll.snaptale.TestAccessTokens;
import com.vertyll.snaptale.TestUsers;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@IntegrationTest
class SecurityRulesIT {

    private static final String KEYCLOAK = "http://localhost:9000/realms/snaptale/protocol/openid-connect";

    @Autowired
    MockMvc mvc;

    @Autowired
    ClientRegistrationRepository registrations;

    @Autowired
    TestUsers users;

    @Test
    void aSessionWhoseAccessTokenIsRejectedIsTreatedAsSignedOut() throws Exception {
        TestUsers.TestUser user = users.create("Odrzucony");
        mvc.perform(get("/api/me/following").with(TestUsers.as(user))).andExpect(status().isOk());
        mvc.perform(get("/api/me/following").with(TestUsers.withRejectedAccessToken(user)))
            .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/me").with(TestUsers.withRejectedAccessToken(user)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.user").isEmpty());
    }

    @Test
    void anonymousVisitorsReadButDoNotWrite() throws Exception {
        mvc.perform(get("/api/me")).andExpect(status().isOk()).andExpect(jsonPath("$.user").isEmpty());
        mvc.perform(get("/api/posts")).andExpect(status().isOk());
        mvc.perform(get("/api/users/suggested")).andExpect(status().isOk());
        mvc.perform(get("/api/translations/pl"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.entries['errors.status.401']").isString());
        mvc.perform(get("/actuator/health/readiness")).andExpect(status().isOk());

        mvc.perform(get("/api/me/following"))
            .andExpect(status().isUnauthorized())
            .andExpect(header().doesNotExist(HttpHeaders.WWW_AUTHENTICATE))
            .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.code").value("errors.status.401"));
        mvc.perform(patch("/api/me").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isUnauthorized());
        mvc.perform(put("/api/posts/1/like").with(csrf())).andExpect(status().isUnauthorized());
    }

    @Test
    void onlyAnAdministratorReachesTheAdministration() throws Exception {
        TestUsers.TestUser user = users.create("Zwykła");

        mvc.perform(get("/api/admin/translations")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/translations").with(TestUsers.as(user)))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("errors.status.403"));
        mvc.perform(get("/api/admin/translations").with(TestUsers.asAdministrator(user))).andExpect(status().isOk());
        mvc.perform(
            get("/api/admin/translations")
                .header("Authorization", "Bearer " + TestAccessTokens.ofAdministrator(user.keycloakId()))
        ).andExpect(status().isOk());
    }

    @Test
    void aPersonIsToldWhetherTheyAreAnAdministrator() throws Exception {
        TestUsers.TestUser user = users.create("Szefowa");

        mvc.perform(get("/api/me").with(TestUsers.as(user))).andExpect(jsonPath("$.administrator").value(false));
        mvc.perform(get("/api/me").with(TestUsers.asAdministrator(user)))
            .andExpect(jsonPath("$.administrator").value(true));
    }

    @Test
    void writesNeedTheCsrfToken() throws Exception {
        mvc.perform(post("/api/auth/logout"))
            .andExpect(status().isForbidden())
            .andExpect(header().doesNotExist(HttpHeaders.WWW_AUTHENTICATE))
            .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.code").value("errors.status.403"));
    }

    @Test
    void signInRedirectsToKeycloakWithPkceInTheChosenLanguage() throws Exception {
        mvc.perform(get("/oauth2/authorization/keycloak").cookie(new Cookie("lang", "en")))
            .andExpect(status().isFound())
            .andExpect(
                header().string(
                    "Location",
                    allOf(
                        startsWith(KEYCLOAK + "/auth?"),
                        containsString("client_id=snaptale-backend"),
                        containsString("code_challenge_method=S256"),
                        containsString("ui_locales=en"),
                        containsString("redirect_uri=http://localhost:4200/login/oauth2/code/keycloak")
                    )
                )
            );
    }

    @Test
    void unknownLanguageFallsBackToPolish() throws Exception {
        mvc.perform(get("/oauth2/authorization/keycloak").cookie(new Cookie("lang", "xx")))
            .andExpect(header().string("Location", containsString("ui_locales=pl")));
    }

    @Test
    void anAccountActionIsPassedOnToKeycloak() throws Exception {
        mvc.perform(get("/oauth2/authorization/keycloak").param("kc_action", "CONFIGURE_TOTP"))
            .andExpect(header().string("Location", containsString("kc_action=CONFIGURE_TOTP")));
    }

    @Test
    void removingACredentialNamedByItsIdIsPassedOnToKeycloak() throws Exception {
        String action = "delete_credential:90062308-97cf-410a-afe5-06680a07a349";
        mvc.perform(get("/oauth2/authorization/keycloak").param("kc_action", action))
            .andExpect(header().string("Location", containsString("kc_action=" + action)));
    }

    @Test
    void anUnknownAccountActionIsDropped() throws Exception {
        for (String action : List.of("delete_account", "delete_credential", "delete_credential:otp")) {
            mvc.perform(get("/oauth2/authorization/keycloak").param("kc_action", action))
                .andExpect(header().string("Location", not(containsString("kc_action"))));
        }
    }

    @Test
    void theSecondFactorIsReadOnlyForASignedInCaller() throws Exception {
        mvc.perform(get("/api/me/second-factor")).andExpect(status().isUnauthorized());
        mvc.perform(
            put("/api/me/language").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"language\":\"en\"}")
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void signOutHandsBackTheKeycloakLogoutUrl() throws Exception {
        mvc.perform(
            post("/api/auth/logout").with(csrf())
                .with(
                    oidcLogin().clientRegistration(registrations.findByRegistrationId("keycloak"))
                        .oidcUser(TestUsers.principal(1, "subject", "ktos@example.com"))
                )
        )
            .andExpect(status().isOk())
            .andExpect(
                jsonPath(
                    "$.logoutUrl",
                    allOf(
                        startsWith(KEYCLOAK + "/logout?"),
                        containsString("id_token_hint=test-id-token"),
                        containsString("post_logout_redirect_uri=http://localhost:4200/")
                    )
                )
            );
    }

    @Test
    void unknownPathsAreDenied() throws Exception {
        mvc.perform(get("/index.php")).andExpect(status().isUnauthorized());
        mvc.perform(get("/index.php").with(oidcLogin().oidcUser(TestUsers.principal(1, "subject", "ktos@example.com"))))
            .andExpect(status().isForbidden());
    }

    @Test
    void aBearerTokenIdentifiesItsAccountWithoutASessionOrCsrfToken() throws Exception {
        TestUsers.TestUser user = users.create("Klient API");
        String bearer = "Bearer " + TestAccessTokens.of(user.keycloakId());

        mvc.perform(get("/api/me").header("Authorization", bearer))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.user.id").value(user.id()));
        mvc.perform(get("/api/me/following").header("Authorization", bearer)).andExpect(status().isOk());
        mvc.perform(put("/api/posts/0/like").header("Authorization", bearer)).andExpect(status().isNotFound());
    }

    @Test
    void anUnknownBearerTokenIsRejected() throws Exception {
        mvc.perform(get("/api/me/following").header("Authorization", "Bearer forged"))
            .andExpect(status().isUnauthorized())
            .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, startsWith("Bearer error=\"invalid_token\"")))
            .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.code").value("errors.status.401"));
    }

    @Test
    void aBearerTokenRefusedAPathIsToldItLacksTheScope() throws Exception {
        TestUsers.TestUser user = users.create("Klient bez prawa");

        mvc.perform(get("/index.php").header("Authorization", "Bearer " + TestAccessTokens.of(user.keycloakId())))
            .andExpect(status().isForbidden())
            .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer error=\"insufficient_scope\""))
            .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.code").value("errors.status.403"));
    }
}
