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
    static final String ARGS = "args";

    private static final String DESCRIPTIONS = "https://github.com/vertyll/snaptale/blob/main/docs/problems.md#";
    private static final Pattern CATALOG = Pattern.compile("^(errors|validation)\\.");
    private static final Pattern WORD_BOUNDARY = Pattern.compile("\\.|(?<=[a-z0-9])(?=[A-Z])");

    private Problems() {
    }

    public static ProblemDetail of(HttpStatusCode status, String code, Map<String, Object> args) {
        ProblemDetail problem = ProblemDetail.forStatus(status);
        if (!code.startsWith(MessageKeys.HTTP_STATUS_PREFIX)) {
            String title = titleOf(code);
            problem.setType(URI.create(DESCRIPTIONS + title.toLowerCase(Locale.ROOT).replace(' ', '-')));
            problem.setTitle(title);
        }
        problem.setProperty(CODE, code);
        problem.setProperty(ARGS, args);
        return problem;
    }

    /** {@code Comment not owner} of {@code errors.comment.notOwner}. */
    static String titleOf(String code) {
        String words = WORD_BOUNDARY.matcher(CATALOG.matcher(code).replaceFirst("")).replaceAll(" ");
        return StringUtils.capitalize(words.toLowerCase(Locale.ROOT));
    }
}
