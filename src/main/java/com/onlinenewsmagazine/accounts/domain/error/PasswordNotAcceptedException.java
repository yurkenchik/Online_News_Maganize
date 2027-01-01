package com.onlinenewsmagazine.accounts.domain.error;

import com.onlinenewsmagazine.shared.DomainException;
import com.onlinenewsmagazine.shared.ErrorKind;
import java.util.List;

/** The password breaks the rule; the details name each broken part. */
public final class PasswordNotAcceptedException extends DomainException {

    public PasswordNotAcceptedException(List<String> brokenParts) {
        super(
                "accounts.password-not-accepted",
                ErrorKind.NOT_VALID,
                "This password can't be used. It needs: " + String.join(", ", brokenParts) + ".",
                false,
                brokenParts);
    }
}
