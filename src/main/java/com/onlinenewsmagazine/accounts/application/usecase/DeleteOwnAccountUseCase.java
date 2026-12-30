package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.error.AccountNotFoundException;
import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.port.AccountEvents;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.shared.Actor;
import com.onlinenewsmagazine.shared.InOneTransaction;
import java.time.Clock;

/** ACC-BR-09: a person ends their own account for good; it acts on nobody else's. */
public class DeleteOwnAccountUseCase {

    private final AccountRepository accountRepository;
    private final AccountEvents accountEvents;
    private final Clock clock;

    public DeleteOwnAccountUseCase(AccountRepository accountRepository, AccountEvents accountEvents, Clock clock) {
        this.accountRepository = accountRepository;
        this.accountEvents = accountEvents;
        this.clock = clock;
    }

    @InOneTransaction
    public void execute(Actor actor) {
        Account account = accountRepository.findById(actor.accountId()).orElseThrow(AccountNotFoundException::new);
        account.deleteByHolder(clock.instant());
        accountRepository.save(account);
        account.takeEvents().forEach(accountEvents::raise);
    }
}
