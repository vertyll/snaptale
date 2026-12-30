package com.vertyll.snaptale.common;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import static org.assertj.core.api.Assertions.assertThat;

class ProblemsTest {

    private static final String HEADING = "## ";

    @Test
    void aKindOfProblemHasTheAddressOfItsDescription() {
        ProblemDetail problem = Problems.of(ErrorCode.COMMENT_NOT_OWNER);

        assertThat(problem.getType())
            .hasToString("https://github.com/vertyll/snaptale/blob/main/docs/problems.md#comment-not-owner");
        assertThat(problem.getTitle()).isEqualTo("Comment not owner");
    }

    @Test
    void whatTheStatusSaysHasNoTypeOfItsOwn() {
        ProblemDetail problem = Problems.ofStatus(HttpStatus.NOT_FOUND);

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

        assertThat(described)
            .containsExactlyInAnyOrderElementsOf(Arrays.stream(ErrorCode.values()).map(Problems::titleOf).toList());
    }
}
