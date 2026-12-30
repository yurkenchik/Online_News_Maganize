package com.onlinenewsmagazine.accounts.domain.error;

import com.onlinenewsmagazine.shared.DomainException;
import com.onlinenewsmagazine.shared.ErrorKind;

/** The roles asked for can't be held together, or are not enough for a staff account (NEWS-DEC-10). */
public final class RolesNotValidException extends DomainException {

    public RolesNotValidException(String reason) {
        super("accounts.roles-not-valid", ErrorKind.NOT_VALID, reason);
    }
}
