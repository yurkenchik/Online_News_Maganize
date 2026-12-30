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

    private final AccountRepository accountRepository;

    public AccountsStandingAdapter(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public Optional<AccountStanding> standingOf(AccountId accountId) {
        return accountRepository.findById(accountId).map(AccountsStandingAdapter::toStanding);
    }

    private static AccountStanding toStanding(Account account) {
        return new AccountStanding(
                account.id(),
                account.status() == AccountStatus.BLOCKED,
                account.block().map(block -> block.reason().value()),
                account.roles(),
                account.signInNumber(),
                account.administratorLevel());
    }
}
