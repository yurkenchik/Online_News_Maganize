package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.command.BlockAccountCommand;
import com.onlinenewsmagazine.accounts.application.error.AccountNotFoundException;
import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** An Administrator blocks a person for a reason; the due day of the deletion is saved with the block. */
@Service
public class BlockAccountUseCase {

    private final AccountRepository accountRepository;
    private final Clock clock;

    public BlockAccountUseCase(AccountRepository accountRepository, Clock clock) {
        this.accountRepository = accountRepository;
        this.clock = clock;
    }

    @Transactional
    public void execute(BlockAccountCommand command) {
        Account.requireAdministrator(command.actor());
        Account account = accountRepository.findById(command.accountId()).orElseThrow(AccountNotFoundException::new);
        account.block(command.reason(), command.actor(), clock.instant());
        accountRepository.save(account);
    }
}
