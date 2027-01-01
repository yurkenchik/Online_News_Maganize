package com.onlinenewsmagazine.shared;

import java.util.List;

/**
 * Base of every domain error: a stable code, its kind, whether a retry may help, and what exactly to correct
 * (ARC-107, ARC-109, ARC-110).
 */
public abstract class DomainException extends RuntimeException {

    private final String code;
    private final ErrorKind kind;
    private final boolean retryable;
    private final List<String> details;

    protected DomainException(String code, ErrorKind kind, String message, boolean retryable, List<String> details) {
        super(message);
        this.code = code;
        this.kind = kind;
        this.retryable = retryable;
        this.details = List.copyOf(details);
    }

    protected DomainException(String code, ErrorKind kind, String message) {
        this(code, kind, message, false, List.of());
    }

    public String code() {
        return code;
    }

    public ErrorKind kind() {
        return kind;
    }

    public boolean isRetryable() {
        return retryable;
    }

    public List<String> details() {
        return details;
    }
}
