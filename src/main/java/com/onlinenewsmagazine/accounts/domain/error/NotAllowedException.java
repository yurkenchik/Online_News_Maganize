package com.onlinenewsmagazine.accounts.domain.error;

import com.onlinenewsmagazine.shared.DomainException;
import com.onlinenewsmagazine.shared.ErrorKind;

/** The person asking may not do this to that account (NEWS-DEC-47). */
public final class NotAllowedException extends DomainException {

    public NotAllowedException() {
        super("accounts.not-allowed", ErrorKind.NOT_ALLOWED, "You are not allowed to do this.");
    }
}
