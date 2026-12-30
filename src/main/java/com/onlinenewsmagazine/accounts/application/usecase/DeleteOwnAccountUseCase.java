package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.error.AccountNotFoundException;
import com.onlinenewsmagazine.accounts.domain.port.AccountEvents;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.shared.Actor;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ACC-BR-09: a person ends their own account for good; it acts on nobody else's. */
@Service
public class DeleteOwnAccountUseCase {

    private final AccountRepository accounts;
    private final AccountEvents events;
    private final Clock clock;

    public DeleteOwnAccountUseCase(AccountRepository accounts, AccountEvents events, Clock clock) {
        this.accounts = accounts;
        this.events = events;
        this.clock = clock;
    }

    @Transactional
    public void execute(Actor actor) {
        Account account = accounts.findById(actor.accountId()).orElseThrow(AccountNotFoundException::new);
        account.deleteByHolder(clock.instant());
        accounts.save(account);
        account.takeEvents().forEach(events::raise);
    }
}
