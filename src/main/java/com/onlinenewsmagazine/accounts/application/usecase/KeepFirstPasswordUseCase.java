package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.error.AccountNotFoundException;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.shared.Actor;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ACC-BR-06: a staff member keeps the password they were given, and is not asked again. */
@Service
public class KeepFirstPasswordUseCase {

    private final AccountRepository accounts;
    private final Clock clock;

    public KeepFirstPasswordUseCase(AccountRepository accounts, Clock clock) {
        this.accounts = accounts;
        this.clock = clock;
    }

    @Transactional
    public void execute(Actor actor) {
        Account account = accounts.findById(actor.accountId()).orElseThrow(AccountNotFoundException::new);
        account.keepFirstPassword(clock.instant());
        accounts.save(account);
    }
}
