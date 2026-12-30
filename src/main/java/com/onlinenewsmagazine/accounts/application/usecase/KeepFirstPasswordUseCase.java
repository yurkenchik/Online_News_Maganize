package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.error.AccountNotFoundException;
import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.shared.Actor;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ACC-BR-06: a staff member keeps the password they were given, and is not asked again. */
@Service
public class KeepFirstPasswordUseCase {

    private final AccountRepository accountRepository;
    private final Clock clock;

    public KeepFirstPasswordUseCase(AccountRepository accountRepository, Clock clock) {
        this.accountRepository = accountRepository;
        this.clock = clock;
    }

    @Transactional
    public void execute(Actor actor) {
        Account account = accountRepository.findById(actor.accountId()).orElseThrow(AccountNotFoundException::new);
        if (account.keepFirstPassword(clock.instant())) {
            accountRepository.save(account);
        }
    }
}
