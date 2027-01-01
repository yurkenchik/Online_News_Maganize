package com.onlinenewsmagazine.accounts.application.result;

import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.vo.EmailAddress;
import com.onlinenewsmagazine.shared.AdministratorLevel;
import com.onlinenewsmagazine.shared.Role;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** What a person sees of an account. */
public record AccountView(
        UUID accountId,
        String email,
        List<Role> roles,
        Optional<AdministratorLevel> administratorLevel,
        boolean firstPasswordOffer) {

    public static AccountView of(Account account) {
        return new AccountView(
                account.id().value(),
                account.email().map(EmailAddress::value).orElseThrow(),
                account.roles().stream().sorted().toList(),
                account.administratorLevel(),
                account.firstPasswordOffer());
    }
}
