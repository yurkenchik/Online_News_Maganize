package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.domain.port.AccountEvents;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.InOneTransaction;
import java.time.Clock;

/** ACC-BR-10: the system deletes one blocked account whose due day has come, in a transaction of its own. */
public class DeleteDueAccountUseCase {

    private final AccountRepository accountRepository;
    private final AccountEvents accountEvents;
    private final Clock clock;

    public DeleteDueAccountUseCase(AccountRepository accountRepository, AccountEvents accountEvents, Clock clock) {
        this.accountRepository = accountRepository;
        this.accountEvents = accountEvents;
        this.clock = clock;
    }

    /** An account that is already deleted is left as it is. */
    @InOneTransaction
    public void execute(AccountId accountId) {
        accountRepository.findById(accountId).ifPresent(account -> {
            account.deleteWhenDue(clock.instant());
            accountRepository.save(account);
            account.takeEvents().forEach(accountEvents::raise);
        });
    }
}
