package com.onlinenewsmagazine.accounts.application.published;

import com.onlinenewsmagazine.shared.AccountId;

/** Published query: any module asks Accounts about an account ID (ACC-FR-03). */
public interface GetAccount {

    AccountAnswer execute(AccountId accountId);
}
