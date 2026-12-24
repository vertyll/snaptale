package com.vertyll.snaptale.common;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CursorTest {

    @Test
    void comesBackFromItsText() {
        Cursor cursor = new Cursor(Instant.parse("2026-12-24T10:15:30.123456Z"), 42);

        assertThat(Cursor.valueOf(cursor.asText())).isEqualTo(cursor);
    }

    @Test
    void isTheStartWithoutAText() {
        assertThat(Cursor.valueOf("")).isEqualTo(Cursor.START);
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "42",
            "2026-12-24T10:15:30Z",
            "yesterday|42",
            "2026-12-24T10:15:30Z|last"
        }
    )
    void refusesWhatIsNotACursor(String text) {
        String encoded = Base64.getUrlEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> Cursor.valueOf(encoded)).isInstanceOfAny(RuntimeException.class);
    }
}
