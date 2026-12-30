package com.vertyll.snaptale.common;

import java.io.Serial;
import java.util.Map;

/** A refusal: why, as an {@link ErrorCode}, and the arguments of its text. */
public class ApiException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final ErrorCode errorCode;
    // An argument of a text may be any value, so the map cannot require Serializable ones.
    @SuppressWarnings("java:S1948")
    private final Map<String, Object> messageArgs;

    public ApiException(ErrorCode errorCode) {
        this(errorCode, Map.of());
    }

    public ApiException(ErrorCode errorCode, Map<String, Object> messageArgs) {
        super(errorCode.key());
        this.errorCode = errorCode;
        this.messageArgs = Map.copyOf(messageArgs);
    }

    public ApiException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.key(), cause);
        this.errorCode = errorCode;
        this.messageArgs = Map.of();
    }

    public ErrorCode errorCode() {
        return errorCode;
    }

    public Map<String, Object> messageArgs() {
        return messageArgs;
    }
}
