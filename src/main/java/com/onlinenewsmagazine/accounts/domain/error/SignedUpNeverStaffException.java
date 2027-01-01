package com.onlinenewsmagazine.accounts.domain.error;

import com.onlinenewsmagazine.shared.DomainException;
import com.onlinenewsmagazine.shared.ErrorKind;

/** Only a staff account created by an Administrator holds staff roles (NEWS-DEC-58). */
public final class SignedUpNeverStaffException extends DomainException {

    public SignedUpNeverStaffException() {
        super(
                "accounts.signed-up-never-staff",
                ErrorKind.CONFLICT,
                "This person signed up as a Reader. Create a separate staff account for them.");
    }
}
