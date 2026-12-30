package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.shared.AccountId;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ACC-BR-10: the system deletes one blocked account whose due day has come, in a transaction of its own. */
@Service
public class DeleteDueAccount {

    private final AccountRepository accounts;
    private final Clock clock;

    public DeleteDueAccount(AccountRepository accounts, Clock clock) {
        this.accounts = accounts;
        this.clock = clock;
    }

    /** An account that is already deleted is left as it is. */
    @Transactional
    public void execute(AccountId accountId) {
        accounts.findById(accountId).ifPresent(account -> {
            account.deleteWhenDue(LocalDate.now(clock));
            accounts.save(account);
        });
    }
}
