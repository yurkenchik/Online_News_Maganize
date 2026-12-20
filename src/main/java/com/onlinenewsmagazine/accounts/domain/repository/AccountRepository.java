package com.onlinenewsmagazine.accounts.domain.repository;

import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.shared.AccountId;
import java.util.Optional;

/** Accounts in schema accounts, with their status and role history (NEWS-DEC-63, NEWS-DEC-65). */
public interface AccountRepository {

    Optional<Account> findById(AccountId accountId);

    void save(Account account);
}
