package com.vertyll.snaptale.config;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.jspecify.annotations.Nullable;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Has a request handled under its flow id, taken from the {@code X-Flow-ID} header or made here: every line logged for
 * the request has it, and the response returns it, so whoever reports a fault can say which request it was. It runs
 * before every other filter, so that what they log and refuse has the id too.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class FlowIdFilter extends OncePerRequestFilter {

    static final String HEADER = "X-Flow-ID";

    /** The key of the logging context the id stands under, which {@code logging.pattern.correlation} prints. */
    static final String LOG_KEY = "flow_id";

    /** What is taken from a caller; anything else, such as a line break, could forge a line of the log. */
    private static final Pattern FORM = Pattern.compile("[a-zA-Z0-9/+_=-]{1,128}");

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain chain
    ) throws ServletException, IOException {
        String given = response.getHeader(HEADER);
        String flowId = given == null ? flowIdOf(request.getHeader(HEADER)) : given;
        response.setHeader(HEADER, flowId);
        MDC.put(LOG_KEY, flowId);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(LOG_KEY);
        }
    }

    /** The error page the container forwards to is written under the id the request had. */
    @Override
    protected boolean shouldNotFilterErrorDispatch() {
        return false;
    }

    /** So is what an asynchronous request does after its thread was given back. */
    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return false;
    }

    private static String flowIdOf(@Nullable String received) {
        return received != null && FORM.matcher(received).matches() ? received : UUID.randomUUID().toString();
    }
}
