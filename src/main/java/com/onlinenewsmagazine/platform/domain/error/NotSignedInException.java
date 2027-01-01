package com.onlinenewsmagazine.platform.domain.error;

import com.onlinenewsmagazine.shared.DomainException;
import com.onlinenewsmagazine.shared.ErrorKind;

/** The action needs a signed-in person, and the request came from a Visitor. */
public final class NotSignedInException extends DomainException {

    public NotSignedInException() {
        super("platform.not-signed-in", ErrorKind.NOT_SIGNED_IN, "Please sign in to do this.");
    }
}
