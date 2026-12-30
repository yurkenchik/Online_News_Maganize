package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.published.AccountAnswer;
import com.onlinenewsmagazine.accounts.application.published.GetAccount;
import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.enums.AccountStatus;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.shared.AccountId;
import org.springframework.stereotype.Service;

/** ACC-FR-03: answers any module about an account ID: existing, deleted or unknown (ACC-DEC-26). */
@Service
public class AnswerAboutAccountUseCase implements GetAccount {

    private final AccountRepository accountRepository;

    public AnswerAboutAccountUseCase(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public AccountAnswer execute(AccountId accountId) {
        return accountRepository
                .findById(accountId)
                .map(AnswerAboutAccountUseCase::existing)
                .orElseGet(() -> accountRepository.wasDeleted(accountId)
                        ? new AccountAnswer.Deleted(accountId)
                        : new AccountAnswer.Unknown(accountId));
    }

    private static AccountAnswer existing(Account account) {
        return new AccountAnswer.Existing(
                account.id(), account.status() == AccountStatus.BLOCKED, account.roles(), account.administratorLevel());
    }
}
