package com.onlinenewsmagazine.accounts.domain.error;

import com.onlinenewsmagazine.shared.DomainException;
import com.onlinenewsmagazine.shared.ErrorKind;

/** The email is missing or is not a well-formed address. */
public final class EmailNotValidException extends DomainException {

    public EmailNotValidException() {
        super(
                "accounts.email-not-valid",
                ErrorKind.NOT_VALID,
                "Enter a complete email address, such as name@example.com.");
    }
}
