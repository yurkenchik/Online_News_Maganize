package com.onlinenewsmagazine.accounts.application.published;

import com.onlinenewsmagazine.shared.AccountId;

/** Published query: any module asks Accounts about an account ID (ACC-DEC-26). */
public interface GetAccount {

    AccountAnswer execute(AccountId accountId);
}
