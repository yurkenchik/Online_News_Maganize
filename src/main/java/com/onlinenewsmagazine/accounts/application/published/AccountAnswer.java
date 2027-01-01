package com.onlinenewsmagazine.accounts.application.published;

import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.AdministratorLevel;
import com.onlinenewsmagazine.shared.Role;
import java.util.Optional;
import java.util.Set;

/** The three possible answers about an account ID; only an existing account has any data (ACC-DEC-26). */
public sealed interface AccountAnswer {

    AccountId accountId();

    record Existing(
            AccountId accountId, boolean blocked, Set<Role> roles, Optional<AdministratorLevel> administratorLevel)
            implements AccountAnswer {}

    record Deleted(AccountId accountId) implements AccountAnswer {}

    record Unknown(AccountId accountId) implements AccountAnswer {}
}
