package com.onlinenewsmagazine.accounts.domain.event;

import com.onlinenewsmagazine.shared.AccountId;

/** Everything Accounts announces to other modules (system-design.md §5). */
public sealed interface AccountEvent permits AccountCreated, AccountDeleted {

    AccountId accountId();
}
