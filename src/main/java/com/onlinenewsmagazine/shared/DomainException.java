package com.onlinenewsmagazine.shared;

/** Base of every domain error: a stable code and whether a retry may help (ARC-107, ARC-109, ARC-110). */
public abstract class DomainException extends RuntimeException {

    private final String code;
    private final boolean retryable;

    protected DomainException(String code, String message, boolean retryable) {
        super(message);
        this.code = code;
        this.retryable = retryable;
    }

    public String code() {
        return code;
    }

    public boolean isRetryable() {
        return retryable;
    }
}
