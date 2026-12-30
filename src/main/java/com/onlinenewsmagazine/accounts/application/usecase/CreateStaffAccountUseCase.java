package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.command.CreateStaffAccountCommand;
import com.onlinenewsmagazine.accounts.application.result.AccountView;
import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.error.EmailTakenException;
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

/** ACC-BR-05: an Administrator opens an account for a staff member, with a first password and roles. */
@Service
public class CreateStaffAccountUseCase {

    private final AccountRepository accountRepository;
    private final AccountEvents accountEvents;
    private final PasswordHasher passwordHasher;
    private final IdGenerator idGenerator;
    private final Clock clock;

    public CreateStaffAccountUseCase(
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
    public AccountView execute(CreateStaffAccountCommand command) {
        // The account checks this itself; asked here too, so a refusal comes before the slow hashing.
        Account.requireMayGive(command.actor(), command.roles());
        Account.requireStaffRoles(command.roles());
        EmailAddress emailAddress = new EmailAddress(command.email());
        NewPassword newPassword = new NewPassword(command.password());
        if (accountRepository.findByEmail(emailAddress).isPresent()) {
            throw new EmailTakenException();
        }
        Account account = Account.createStaff(
                new AccountId(idGenerator.newId()),
                emailAddress,
                passwordHasher.hash(newPassword),
                command.roles(),
                command.actor(),
                clock.instant());
        accountRepository.save(account);
        account.takeEvents().forEach(accountEvents::raise);
        return AccountView.of(account);
    }
}
