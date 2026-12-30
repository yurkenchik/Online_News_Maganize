package com.onlinenewsmagazine.accounts.domain.repository;

import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.vo.EmailAddress;
import com.onlinenewsmagazine.shared.AccountId;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Accounts in schema accounts, with their status and role history (NEWS-DEC-63, NEWS-DEC-65). */
public interface AccountRepository {

    /** Existing accounts only: a deleted one is not found. */
    Optional<Account> findById(AccountId accountId);

    /** Whether an account with this ID existed and was deleted. */
    boolean wasDeleted(AccountId accountId);

    Optional<Account> findByEmail(EmailAddress email);

    List<AccountId> findDueForDeletion(LocalDate today);

    boolean hasSystemAdministrator();

    /** Saves the account and its new history records together.
     *  Refuses with EmailTakenException when another account has the same email, also at the same moment;
     *  likewise with SystemAdministratorExistsException for a second System Administrator. */
    void save(Account account);
}
