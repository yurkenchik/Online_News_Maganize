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

    private final AccountRepository accounts;
    private final AccountEvents events;
    private final PasswordHasher passwords;
    private final IdGenerator ids;
    private final Clock clock;

    public CreateStaffAccountUseCase(
            AccountRepository accounts, AccountEvents events, PasswordHasher passwords, IdGenerator ids, Clock clock) {
        this.accounts = accounts;
        this.events = events;
        this.passwords = passwords;
        this.ids = ids;
        this.clock = clock;
    }

    @Transactional
    public AccountView execute(CreateStaffAccountCommand command) {
        Account.requireMayGive(command.actor(), command.roles());
        Account.requireStaffRoles(command.roles());
        EmailAddress address = new EmailAddress(command.email());
        NewPassword accepted = new NewPassword(command.password());
        if (accounts.findByEmail(address).isPresent()) {
            throw new EmailTakenException();
        }
        Account account = Account.createStaff(
                new AccountId(ids.newId()),
                address,
                passwords.hash(accepted),
                command.roles(),
                command.actor(),
                clock.instant());
        accounts.save(account);
        account.takeEvents().forEach(events::raise);
        return AccountView.of(account);
    }
}
