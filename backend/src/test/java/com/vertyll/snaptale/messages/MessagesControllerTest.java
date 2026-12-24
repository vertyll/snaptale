package com.vertyll.snaptale.messages;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

class MessagesControllerTest {

    private final MockMvcTester mvc = MockMvcTester.of(new MessagesController(JsonMapper.builder().build()));

    @Test
    void theTextsAreSentAgainOnlyOnceTheyHaveChanged() {
        String polish = tag("pl");

        assertThat(mvc.get().uri("/api/messages").param("lang", "pl").header(HttpHeaders.IF_NONE_MATCH, polish))
            .hasStatus(HttpStatus.NOT_MODIFIED)
            .body()
            .isEmpty();
        assertThat(tag("en")).isNotEqualTo(polish);
    }

    private String tag(String language) {
        MvcTestResult answer = mvc.get().uri("/api/messages").param("lang", language).exchange();
        assertThat(answer).hasStatusOk().hasHeader(HttpHeaders.CACHE_CONTROL, "no-cache");
        String tag = answer.getResponse().getHeader(HttpHeaders.ETAG);
        assertThat(tag).isNotNull();
        return tag;
    }
}
