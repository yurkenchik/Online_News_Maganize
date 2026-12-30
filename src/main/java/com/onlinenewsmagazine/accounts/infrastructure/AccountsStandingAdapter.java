package com.onlinenewsmagazine.accounts.infrastructure;

import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.enums.AccountStatus;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.platform.domain.port.AccountStandingSource;
import com.onlinenewsmagazine.platform.domain.vo.AccountStanding;
import com.onlinenewsmagazine.shared.AccountId;
import java.util.Optional;

/** Answers the edge check from the current state of the account, never from memory (NEWS-DEC-62). */
public final class AccountsStandingAdapter implements AccountStandingSource {

    private final AccountRepository accounts;

    public AccountsStandingAdapter(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Override
    public Optional<AccountStanding> standingOf(AccountId accountId) {
        return accounts.findById(accountId)
                .filter(account -> account.status() != AccountStatus.DELETED)
                .map(AccountsStandingAdapter::toStanding);
    }

    private static AccountStanding toStanding(Account account) {
        return new AccountStanding(
                account.id(),
                account.status() == AccountStatus.BLOCKED,
                Optional.empty(),
                account.roles(),
                account.signInNumber(),
                account.administratorLevel());
    }
}
