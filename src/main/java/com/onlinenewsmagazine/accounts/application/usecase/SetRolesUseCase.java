package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.command.SetRolesCommand;
import com.onlinenewsmagazine.accounts.application.error.AccountNotFoundException;
import com.onlinenewsmagazine.accounts.application.result.AccountView;
import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.shared.InOneTransaction;
import java.time.Clock;

/** An Administrator decides which roles a staff member holds. */
public class SetRolesUseCase {

    private final AccountRepository accountRepository;
    private final Clock clock;

    public SetRolesUseCase(AccountRepository accountRepository, Clock clock) {
        this.accountRepository = accountRepository;
        this.clock = clock;
    }

    @InOneTransaction
    public AccountView execute(SetRolesCommand command) {
        Account.requireAdministrator(command.actor());
        Account account = accountRepository.findById(command.accountId()).orElseThrow(AccountNotFoundException::new);
        if (account.setRoles(command.roles(), command.actor(), clock.instant())) {
            accountRepository.save(account);
        }
        return AccountView.of(account);
    }
}
