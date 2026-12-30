package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.command.SignUpCommand;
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

/** ACC-BR-01: a Visitor opens an account with an email and a password, and nothing else. */
@Service
public class SignUpUseCase {

    private final AccountRepository accountRepository;
    private final AccountEvents accountEvents;
    private final PasswordHasher passwordHasher;
    private final IdGenerator idGenerator;
    private final Clock clock;

    public SignUpUseCase(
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
    public AccountView execute(SignUpCommand command) {
        EmailAddress emailAddress = new EmailAddress(command.email());
        NewPassword newPassword = new NewPassword(command.password());
        if (accountRepository.findByEmail(emailAddress).isPresent()) {
            throw new EmailTakenException();
        }
        Account account = Account.signUp(
                new AccountId(idGenerator.newId()), emailAddress, passwordHasher.hash(newPassword), clock.instant());
        accountRepository.save(account);
        account.takeEvents().forEach(accountEvents::raise);
        return AccountView.of(account);
    }
}
