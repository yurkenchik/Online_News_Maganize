package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.command.ChangePasswordCommand;
import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.error.AccountNotFoundException;
import com.onlinenewsmagazine.accounts.domain.port.PasswordHasher;
import com.onlinenewsmagazine.accounts.domain.port.TokenIssuer;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.accounts.domain.vo.NewPassword;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ACC-BR-12: a person replaces their own password; it acts on nobody else's account. */
@Service
public class ChangePasswordUseCase {

    private final AccountRepository accounts;
    private final PasswordHasher passwords;
    private final TokenIssuer tokens;
    private final Clock clock;

    public ChangePasswordUseCase(
            AccountRepository accounts, PasswordHasher passwords, TokenIssuer tokens, Clock clock) {
        this.accounts = accounts;
        this.passwords = passwords;
        this.tokens = tokens;
        this.clock = clock;
    }

    /** Answers a new token for this device; every older one stops working (ACC-DEC-25). */
    @Transactional
    public String execute(ChangePasswordCommand command) {
        NewPassword accepted = new NewPassword(command.newPassword());
        Account account = accounts.findById(command.actor().accountId()).orElseThrow(AccountNotFoundException::new);
        account.changePassword(passwords.hash(accepted), clock.instant());
        accounts.save(account);
        return tokens.issue(account.id(), account.signInNumber(), account.status(), account.roles(), clock.instant());
    }
}
