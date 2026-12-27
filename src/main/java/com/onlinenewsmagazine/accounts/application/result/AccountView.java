package com.onlinenewsmagazine.accounts.application.result;

import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.shared.Role;
import java.util.List;
import java.util.UUID;

/** What a person sees of an account. */
public record AccountView(UUID accountId, String email, List<Role> roles) {

    public static AccountView of(Account account) {
        return new AccountView(
                account.id().value(),
                account.email().value(),
                account.roles().stream().sorted().toList());
    }
}
