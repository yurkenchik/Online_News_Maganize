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

    private final AccountRepository accountRepository;
    private final AccountEvents accountEvents;
    private final PasswordHasher passwordHasher;
    private final IdGenerator idGenerator;
    private final Clock clock;

    public SeedSystemAdministratorUseCase(
            AccountRepository accountRepository,
            AccountEvents accountEvents,
            PasswordHasher passwordHasher,
            IdGenerator idGenerator,
            Clock clock) {
        this.accountRepository = accountRepository;
        this.accountEvents = accountEvents;
        this.passwordHasher = passwordHasher;
        this.idGenerator = idGenerator;
        this.clock = clock;
    }

    @Transactional
    public void execute(SeedSystemAdministratorCommand command) {
        if (accountRepository.hasSystemAdministrator()) {
            throw new SystemAdministratorExistsException();
        }
        EmailAddress emailAddress = new EmailAddress(command.email());
        NewPassword newPassword = new NewPassword(command.password());
        Account account = Account.seedSystemAdministrator(
                new AccountId(idGenerator.newId()), emailAddress, passwordHasher.hash(newPassword), clock.instant());
        accountRepository.save(account);
        account.takeEvents().forEach(accountEvents::raise);
    }
}
