package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.domain.port.AccountEvents;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.shared.AccountId;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ACC-BR-10: the system deletes one blocked account whose due day has come, in a transaction of its own. */
@Service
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
    @Transactional
    public void execute(AccountId accountId) {
        accountRepository.findById(accountId).ifPresent(account -> {
            account.deleteWhenDue(clock.instant());
            accountRepository.save(account);
            account.takeEvents().forEach(accountEvents::raise);
        });
    }
}
