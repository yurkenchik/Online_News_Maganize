package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.command.SeedSystemAdministratorCommand;
import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.error.SystemAdministratorExistsException;
import com.onlinenewsmagazine.accounts.domain.port.AccountEvents;
import com.onlinenewsmagazine.accounts.domain.port.PasswordHasher;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.accounts.domain.vo.EmailAddress;
import com.onlinenewsmagazine.accounts.domain.vo.NewPassword;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.IdGenerator;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ACC-FR-02: gives an environment its one System Administrator; only the operator's seeder calls it. */
@Service
public class SeedSystemAdministratorUseCase {

    private final AccountRepository accounts;
    private final AccountEvents events;
    private final PasswordHasher passwords;
    private final IdGenerator ids;
    private final Clock clock;

    public SeedSystemAdministratorUseCase(
            AccountRepository accounts, AccountEvents events, PasswordHasher passwords, IdGenerator ids, Clock clock) {
        this.accounts = accounts;
        this.events = events;
        this.passwords = passwords;
        this.ids = ids;
        this.clock = clock;
    }

    @Transactional
    public void execute(SeedSystemAdministratorCommand command) {
        if (accounts.hasSystemAdministrator()) {
            throw new SystemAdministratorExistsException();
        }
        EmailAddress address = new EmailAddress(command.email());
        NewPassword accepted = new NewPassword(command.password());
        Account account = Account.seedSystemAdministrator(
                new AccountId(ids.newId()), address, passwords.hash(accepted), clock.instant());
        accounts.save(account);
        account.takeEvents().forEach(events::raise);
    }
}
