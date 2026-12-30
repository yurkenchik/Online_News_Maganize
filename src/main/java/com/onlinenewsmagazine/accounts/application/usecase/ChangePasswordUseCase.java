package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.command.ChangePasswordCommand;
import com.onlinenewsmagazine.accounts.application.error.AccountNotFoundException;
import com.onlinenewsmagazine.accounts.domain.entity.Account;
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

    private final AccountRepository accountRepository;
    private final PasswordHasher passwordHasher;
    private final TokenIssuer tokenIssuer;
    private final Clock clock;

    public ChangePasswordUseCase(
            AccountRepository accountRepository, PasswordHasher passwordHasher, TokenIssuer tokenIssuer, Clock clock) {
        this.accountRepository = accountRepository;
        this.passwordHasher = passwordHasher;
        this.tokenIssuer = tokenIssuer;
        this.clock = clock;
    }

    /** Answers a new token for this device; every older one stops working (ACC-DEC-25). */
    @Transactional
    public String execute(ChangePasswordCommand command) {
        NewPassword newPassword = new NewPassword(command.newPassword());
        Account account =
                accountRepository.findById(command.actor().accountId()).orElseThrow(AccountNotFoundException::new);
        account.changePassword(passwordHasher.hash(newPassword), clock.instant());
        accountRepository.save(account);
        return tokenIssuer.issue(
                account.id(), account.signInNumber(), account.status(), account.roles(), clock.instant());
    }
}
