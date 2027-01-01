package com.onlinenewsmagazine.accounts.domain.error;

import com.onlinenewsmagazine.shared.DomainException;
import com.onlinenewsmagazine.shared.ErrorKind;
import java.util.List;

/** Someone else changed the account between reading and saving it; trying again may help. */
public final class AccountChangedMeanwhileException extends DomainException {

    public AccountChangedMeanwhileException() {
        super(
                "accounts.changed-meanwhile",
                ErrorKind.CONFLICT,
                "This account was changed at the same moment. Please try again.",
                true,
                List.of());
    }
}
