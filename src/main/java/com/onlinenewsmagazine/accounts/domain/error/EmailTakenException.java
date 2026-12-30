package com.onlinenewsmagazine.accounts.domain.error;

import com.onlinenewsmagazine.shared.DomainException;
import com.onlinenewsmagazine.shared.ErrorKind;

/** ACC-BR-02: another account already has exactly this email. */
public final class EmailTakenException extends DomainException {

    public EmailTakenException() {
        super("accounts.email-taken", ErrorKind.CONFLICT, "This email is already taken.");
    }
}
