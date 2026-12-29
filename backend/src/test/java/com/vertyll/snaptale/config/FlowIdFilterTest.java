package com.vertyll.snaptale.config;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

class FlowIdFilterTest {

    private final FlowIdFilter filter = new FlowIdFilter();
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final MockHttpServletResponse response = new MockHttpServletResponse();

    @Test
    void logsAndReturnsTheIdItWasGiven() throws ServletException, IOException {
        request.addHeader(FlowIdFilter.HEADER, "GKY7oDhpSiKY_gAAAABZ_A");

        assertThat(loggedId()).isEqualTo("GKY7oDhpSiKY_gAAAABZ_A");
        assertThat(response.getHeader(FlowIdFilter.HEADER)).isEqualTo("GKY7oDhpSiKY_gAAAABZ_A");
        assertThat(MDC.get(FlowIdFilter.LOG_KEY)).isNull();
    }

    @Test
    void makesAnIdWhereThereIsNone() throws ServletException, IOException {
        assertThat(loggedId()).isNotBlank().isEqualTo(response.getHeader(FlowIdFilter.HEADER));
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "",
            "a b",
            "a\nINFO forged"
        }
    )
    void replacesAnIdItCannotTake(String received) throws ServletException, IOException {
        request.addHeader(FlowIdFilter.HEADER, received);

        assertThat(loggedId()).isNotBlank().isNotEqualTo(received);
    }

    @Test
    void replacesAnIdThatIsTooLong() throws ServletException, IOException {
        String tooLong = "x".repeat(129);
        request.addHeader(FlowIdFilter.HEADER, tooLong);

        assertThat(loggedId()).isNotEqualTo(tooLong);
    }

    @Test
    void writesAnErrorPageUnderTheIdTheRequestHad() throws ServletException, IOException {
        String first = loggedId();

        request.setDispatcherType(DispatcherType.ERROR);

        assertThat(loggedId()).isEqualTo(first);
    }

    @Test
    void returnsTheIdOfARequestThatFailed() throws ServletException, IOException {
        FilterChain failing = mock();
        doThrow(new IllegalStateException("failed")).when(failing).doFilter(request, response);

        assertThatIllegalStateException().isThrownBy(() -> filter.doFilter(request, response, failing));

        assertThat(response.getHeader(FlowIdFilter.HEADER)).isNotBlank();
        assertThat(MDC.get(FlowIdFilter.LOG_KEY)).isNull();
    }

    private @Nullable String loggedId() throws ServletException, IOException {
        AtomicReference<@Nullable String> logged = new AtomicReference<>();
        filter.doFilter(request, response, (_, _) -> logged.set(MDC.get(FlowIdFilter.LOG_KEY)));
        return logged.get();
    }
}
