package com.onlinenewsmagazine.platform.application.error;

import com.onlinenewsmagazine.shared.DomainException;
import com.onlinenewsmagazine.shared.ErrorKind;

/** The token was genuine, but its account is gone or its password has changed since (ACC-DEC-25). */
public final class SignedOutElsewhereException extends DomainException {

    public SignedOutElsewhereException() {
        super("platform.signed-out", ErrorKind.NOT_SIGNED_IN, "You were signed out. Please sign in again.");
    }
}
