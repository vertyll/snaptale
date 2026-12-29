package com.vertyll.snaptale.openapi;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import com.vertyll.snaptale.IntegrationTest;

import static org.assertj.core.api.Assertions.assertThat;

/** The API's description names paths, parameters and fields as the API itself does, and is written out to be linted. */
@IntegrationTest
@TestPropertySource(properties = "springdoc.api-docs.enabled=true")
class ApiDescriptionIT {

    private static final Path DIRECTORY = Path.of("target", "openapi");

    private static final Path DESCRIPTION = DIRECTORY.resolve("openapi.json");

    @Autowired
    MockMvcTester mvc;

    @Test
    void isWrittenOutForTheLinter() throws IOException {
        MvcTestResult description = mvc.get().uri("/v3/api-docs").exchange();
        assertThat(description).hasStatusOk();

        Files.createDirectories(DIRECTORY);
        Files.writeString(DESCRIPTION, description.getResponse().getContentAsString(StandardCharsets.UTF_8));

        assertThat(DESCRIPTION).isNotEmptyFile();
    }

    @Test
    void saysWhatAnEndpointAsksForAndHowItRefuses() {
        assertThat(mvc.get().uri("/v3/api-docs")).bodyJson().satisfies(description -> {
            assertThat(description).extractingPath("$.paths['/admin/translations'].get.security[*].bearerAuth[0]")
                .asArray()
                .containsExactly("ADMIN");
            assertThat(description).extractingPath("$.paths['/me/feed'].get.security[*].bearerAuth[0]")
                .asArray()
                .containsExactly("uid");
            assertThat(description).extractingPath("$.paths['/translations/{language}'].get.security")
                .asArray()
                .isEmpty();
            assertThat(description).extractingPath(
                "$.paths['/admin/translations/{key}/{language}'].put.responses['409'].content['application/problem+json'].schema['$ref']"
            ).isEqualTo("#/components/schemas/Problem");
        });
    }

    @Test
    void namesTheAnswerAndThePurposeOfEveryEndpoint() {
        assertThat(mvc.get().uri("/v3/api-docs")).bodyJson().satisfies(description -> {
            assertThat(description).extractingPath("$.paths[*][*].responses")
                .asArray()
                .isNotEmpty()
                .allSatisfy(
                    responses -> assertThat(((Map<?, ?>) responses).keySet())
                        .anySatisfy(status -> assertThat(status).asString().startsWith("2"))
                );
            assertThat(description).extractingPath("$.paths[*][*]")
                .asArray()
                .allSatisfy(operation -> assertThat(((Map<?, ?>) operation).get("summary")).isNotNull());
        });
    }

    @Test
    void isInSnakeCaseAndNamesNoArgumentTheRequestItselfFillsIn() {
        assertThat(mvc.get().uri("/v3/api-docs")).bodyText()
            .contains("\"default_text\"", "\"x-api-id\"", "\"x-audience\"", "Extensible enum.")
            .doesNotContain("\"/api/", "\"defaultText\"", "\"CurrentUser\"", "\"Viewer\"");
    }
}
