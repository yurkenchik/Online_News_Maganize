package com.onlinenewsmagazine.accounts.domain.repository;

import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.vo.EmailAddress;
import com.onlinenewsmagazine.shared.AccountId;
import java.util.Optional;

/** Accounts in schema accounts, with their status and role history (NEWS-DEC-63, NEWS-DEC-65). */
public interface AccountRepository {

    Optional<Account> findById(AccountId accountId);

    Optional<Account> findByEmail(EmailAddress email);

    boolean hasSystemAdministrator();

    /** Refuses with EmailTakenException when another account has the same email, also at the same moment;
     *  likewise with SystemAdministratorExistsException for a second System Administrator. */
    void save(Account account);
}
