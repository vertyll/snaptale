package com.vertyll.snaptale.common;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class CursorSealTest {

    private static final String PUBLIC_URL = "https://snaptale.example/api";
    private static final Cursor CURSOR = new Cursor(Instant.parse("2026-12-24T10:15:30.123456Z"), 42);

    private final CursorSeal seal = new CursorSeal(new PagingProperties(key(32), PUBLIC_URL));

    @Test
    void opensWhatItSealed() {
        assertThat(seal.open(seal.seal(CURSOR, posts("sea")), posts("sea"))).isEqualTo(CURSOR);
    }

    @Test
    void doesNotShowWhatIsInside() {
        byte[] text = Base64.getUrlDecoder().decode(seal.seal(CURSOR, posts("sea")));

        assertThat(new String(text, StandardCharsets.ISO_8859_1)).doesNotContain("2026", "42");
        assertThat(seal.seal(CURSOR, posts("sea"))).isNotEqualTo(seal.seal(CURSOR, posts("sea")));
    }

    @Test
    void refusesACursorOfAnotherList() {
        String text = seal.seal(CURSOR, posts("sea"));

        assertThatIllegalArgumentException().isThrownBy(() -> seal.open(text, posts("mountains")));
        assertThatIllegalArgumentException()
            .isThrownBy(() -> seal.open(text, new MockHttpServletRequest("GET", "/users/1/posts")));
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "42",
            "MjAyNi0xMi0yNFQxMDoxNTozMFp8NDI",
            "not base64!"
        }
    )
    void refusesWhatIsNotACursor(String text) {
        assertThatIllegalArgumentException().isThrownBy(() -> seal.open(text, posts("sea")));
    }

    @Test
    void needsAKeyOfTheRightLength() {
        PagingProperties shortKey = new PagingProperties(key(16), PUBLIC_URL);

        assertThatIllegalArgumentException().isThrownBy(() -> new CursorSeal(shortKey));
    }

    private static MockHttpServletRequest posts(String search) {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/posts");
        request.setParameter("q", search);
        return request;
    }

    private static String key(int bytes) {
        return Base64.getEncoder().encodeToString(new byte[bytes]);
    }
}
