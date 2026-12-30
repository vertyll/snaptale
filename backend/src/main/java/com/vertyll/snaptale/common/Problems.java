package com.vertyll.snaptale.common;

import java.net.URI;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.util.StringUtils;

/**
 * Builds the problem document (RFC 9457) of a refusal. A kind of problem has a type, the address of its description in
 * {@code docs/problems.md}, and a title, both made from its code. A problem that says no more than its status has
 * neither: its type is then {@code about:blank}.
 */
public final class Problems {

    static final String CODE = "code";
    private static final String ARGS = "args";
    private static final String STATUS_PREFIX = "errors.status.";

    private static final String DESCRIPTIONS = "https://github.com/vertyll/snaptale/blob/main/docs/problems.md#";
    private static final Pattern CATALOG = Pattern.compile("^(errors|validation)\\.");
    private static final Pattern WORD_BOUNDARY = Pattern.compile("\\.|(?<=[a-z0-9])(?=[A-Z])");

    private Problems() {
    }

    public static ProblemDetail of(ErrorCode errorCode) {
        return of(errorCode, Map.of());
    }

    public static ProblemDetail of(ErrorCode errorCode, Map<String, Object> args) {
        ProblemDetail problem = ProblemDetail.forStatus(errorCode.status());
        String title = titleOf(errorCode);
        problem.setType(URI.create(DESCRIPTIONS + title.toLowerCase(Locale.ROOT).replace(' ', '-')));
        problem.setTitle(title);
        return withCode(problem, errorCode.key(), args);
    }

    /** The problem that says no more than its status. */
    public static ProblemDetail ofStatus(HttpStatusCode status) {
        return withCodeOfStatus(ProblemDetail.forStatus(status), status);
    }

    static ProblemDetail withCodeOfStatus(ProblemDetail problem, HttpStatusCode status) {
        return withCode(problem, STATUS_PREFIX + status.value(), Map.of());
    }

    private static ProblemDetail withCode(ProblemDetail problem, String code, Map<String, Object> args) {
        problem.setProperty(CODE, code);
        problem.setProperty(ARGS, args);
        return problem;
    }

    /** {@code Comment not owner} of {@code errors.comment.notOwner}. */
    static String titleOf(ErrorCode errorCode) {
        String words = WORD_BOUNDARY.matcher(CATALOG.matcher(errorCode.key()).replaceFirst("")).replaceAll(" ");
        return StringUtils.capitalize(words.toLowerCase(Locale.ROOT));
    }
}
