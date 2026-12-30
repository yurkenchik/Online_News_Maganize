package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.command.SetRolesCommand;
import com.onlinenewsmagazine.accounts.application.result.AccountView;
import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.error.AccountNotFoundException;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** An Administrator decides which roles a staff member holds. */
@Service
public class SetRolesUseCase {

    private final AccountRepository accounts;
    private final Clock clock;

    public SetRolesUseCase(AccountRepository accounts, Clock clock) {
        this.accounts = accounts;
        this.clock = clock;
    }

    @Transactional
    public AccountView execute(SetRolesCommand command) {
        Account.requireAdministrator(command.actor());
        Account account = accounts.findById(command.accountId()).orElseThrow(AccountNotFoundException::new);
        account.setRoles(command.roles(), command.actor(), clock.instant());
        accounts.save(account);
        return AccountView.of(account);
    }
}
