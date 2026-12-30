package com.vertyll.snaptale.common;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class ProblemsTest {

    private static final String HEADING = "## ";

    /** What is said of a row of an imported spreadsheet, within the problem of the whole file. */
    private static final List<String> OF_ROWS = List.of(
        MessageKeys.TRANSLATION_IMPORT_UNKNOWN_KEY,
        MessageKeys.TRANSLATION_IMPORT_DUPLICATE_KEY,
        MessageKeys.TRANSLATION_IMPORT_LOCKED_KEY,
        MessageKeys.TRANSLATION_IMPORT_EMPTY_MESSAGE,
        MessageKeys.TRANSLATION_IMPORT_TOO_LONG,
        MessageKeys.TRANSLATION_IMPORT_INVALID_MESSAGE,
        MessageKeys.TRANSLATION_IMPORT_PLURAL_FORMS,
        MessageKeys.TRANSLATION_IMPORT_UNKNOWN_PLACEHOLDERS
    );

    @Test
    void aKindOfProblemHasTheAddressOfItsDescription() {
        ProblemDetail problem = Problems.of(HttpStatus.CONFLICT, "errors.comment.notOwner", Map.of());

        assertThat(problem.getType())
            .hasToString("https://github.com/vertyll/snaptale/blob/main/docs/problems.md#comment-not-owner");
        assertThat(problem.getTitle()).isEqualTo("Comment not owner");
    }

    @Test
    void whatTheStatusSaysHasNoTypeOfItsOwn() {
        ProblemDetail problem = Problems.of(HttpStatus.NOT_FOUND, MessageKeys.HTTP_STATUS_PREFIX + 404, Map.of());

        assertThat(problem.getType()).isNull();
        assertThat(problem.getTitle()).isEqualTo("Not Found");
    }

    @Test
    void everyKindOfProblemIsDescribed() throws IOException {
        List<String> described = Files.readAllLines(Path.of("../docs/problems.md"))
            .stream()
            .filter(line -> line.startsWith(HEADING))
            .map(line -> line.substring(HEADING.length()))
            .toList();

        List<String> kinds = Arrays.stream(MessageKeys.class.getDeclaredFields())
            .filter(field -> field.getType() == String.class)
            .map(ProblemsTest::keyIn)
            .filter(key -> key.startsWith("errors."))
            .filter(key -> !key.startsWith(MessageKeys.HTTP_STATUS_PREFIX) && !OF_ROWS.contains(key))
            .map(Problems::titleOf)
            .toList();

        assertThat(described).containsExactlyInAnyOrderElementsOf(kinds);
    }

    private static String keyIn(Field constant) {
        return (String) ReflectionTestUtils.getField(MessageKeys.class, constant.getName());
    }
}
