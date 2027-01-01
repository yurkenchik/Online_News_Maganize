package com.onlinenewsmagazine.accounts.application.error;

import com.onlinenewsmagazine.shared.DomainException;
import com.onlinenewsmagazine.shared.ErrorKind;

/** One answer for an unknown email and a wrong password, so nobody learns which emails have an account. */
public final class WrongSignInDetailsException extends DomainException {

    public WrongSignInDetailsException() {
        super("accounts.wrong-sign-in-details", ErrorKind.NOT_SIGNED_IN, "The email or the password is wrong.");
    }
}
