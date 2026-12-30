package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.result.AccountView;
import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.error.EmailTakenException;
import com.onlinenewsmagazine.accounts.domain.port.AccountEvents;
import com.onlinenewsmagazine.accounts.domain.port.PasswordHasher;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.accounts.domain.vo.EmailAddress;
import com.onlinenewsmagazine.accounts.domain.vo.NewPassword;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.Actor;
import com.onlinenewsmagazine.shared.IdGenerator;
import com.onlinenewsmagazine.shared.Role;
import java.time.Clock;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ACC-BR-05: an Administrator opens an account for a staff member, with a first password and roles. */
@Service
public class CreateStaffAccount {

    private final AccountRepository accounts;
    private final AccountEvents events;
    private final PasswordHasher passwords;
    private final IdGenerator ids;
    private final Clock clock;

    public CreateStaffAccount(
            AccountRepository accounts, AccountEvents events, PasswordHasher passwords, IdGenerator ids, Clock clock) {
        this.accounts = accounts;
        this.events = events;
        this.passwords = passwords;
        this.ids = ids;
        this.clock = clock;
    }

    @Transactional
    public AccountView execute(String email, String password, Set<Role> roles, Actor actor) {
        Account.requireMayGive(actor, roles);
        Account.requireStaffRoles(roles);
        EmailAddress address = new EmailAddress(email);
        NewPassword accepted = new NewPassword(password);
        if (accounts.findByEmail(address).isPresent()) {
            throw new EmailTakenException();
        }
        Account account = Account.createStaff(
                new AccountId(ids.newId()), address, passwords.hash(accepted), roles, actor, clock.instant());
        accounts.save(account);
        account.takeEvents().forEach(events::raise);
        return AccountView.of(account);
    }
}
