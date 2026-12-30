package com.onlinenewsmagazine.accounts.domain.error;

import com.onlinenewsmagazine.shared.DomainException;
import com.onlinenewsmagazine.shared.ErrorKind;

/** Nothing changes a blocked account any more, except its deletion (ACC-DEC-15). */
public final class AlreadyBlockedException extends DomainException {

    public AlreadyBlockedException() {
        super(
                "accounts.already-blocked",
                ErrorKind.CONFLICT,
                "This account is blocked. A block is final and ends with the account's deletion.");
    }
}
