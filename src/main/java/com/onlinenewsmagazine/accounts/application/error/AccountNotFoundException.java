package com.onlinenewsmagazine.accounts.application.error;

import com.onlinenewsmagazine.shared.DomainException;
import com.onlinenewsmagazine.shared.ErrorKind;

/** No existing account has this ID or email. */
public final class AccountNotFoundException extends DomainException {

    public AccountNotFoundException() {
        super("accounts.not-found", ErrorKind.NOT_FOUND, "There is no such account.");
    }
}
