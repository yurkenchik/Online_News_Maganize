package com.onlinenewsmagazine.accounts.presentation;

import com.onlinenewsmagazine.accounts.application.result.AccountView;
import com.onlinenewsmagazine.shared.AdministratorLevel;
import com.onlinenewsmagazine.shared.Role;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** An account as the API shows it; the application's own shape can change without it (ARC-156). */
record AccountResponse(
        UUID accountId,
        String email,
        List<Role> roles,
        Optional<AdministratorLevel> administratorLevel,
        boolean firstPasswordOffer) {

    static AccountResponse of(AccountView account) {
        return new AccountResponse(
                account.accountId(),
                account.email(),
                account.roles(),
                account.administratorLevel(),
                account.firstPasswordOffer());
    }
}
