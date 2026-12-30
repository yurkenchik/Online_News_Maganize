package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.command.SignInCommand;
import com.onlinenewsmagazine.accounts.application.error.BlockedException;
import com.onlinenewsmagazine.accounts.application.error.WrongSignInDetailsException;
import com.onlinenewsmagazine.accounts.application.result.AccountView;
import com.onlinenewsmagazine.accounts.application.result.SignedIn;
import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.error.EmailNotValidException;
import com.onlinenewsmagazine.accounts.domain.port.PasswordHasher;
import com.onlinenewsmagazine.accounts.domain.port.TokenIssuer;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.accounts.domain.vo.EmailAddress;
import com.onlinenewsmagazine.accounts.domain.vo.NewPassword;
import com.onlinenewsmagazine.accounts.domain.vo.PasswordHash;
import java.time.Clock;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** ACC-BR-04: recognises a returning person by their email and password, and gives their browser a token. */
@Service
public class SignInUseCase {

    private final AccountRepository accountRepository;
    private final PasswordHasher passwordHasher;
    private final TokenIssuer tokenIssuer;
    private final Clock clock;
    private final PasswordHash nobodysPassword;

    public SignInUseCase(
            AccountRepository accountRepository, PasswordHasher passwordHasher, TokenIssuer tokenIssuer, Clock clock) {
        this.accountRepository = accountRepository;
        this.passwordHasher = passwordHasher;
        this.tokenIssuer = tokenIssuer;
        this.clock = clock;
        this.nobodysPassword = passwordHasher.hash(new NewPassword("Nobody-has-1"));
    }

    public SignedIn execute(SignInCommand command) {
        Optional<Account> found = findByEmail(command.email());
        // An unknown email costs one check too, so the time taken doesn't tell which emails have an account.
        boolean matches = passwordHasher.matches(
                command.password(), found.flatMap(Account::passwordHash).orElse(nobodysPassword));
        Account account = found.filter(known -> matches).orElseThrow(WrongSignInDetailsException::new);
        account.block().ifPresent(block -> {
            throw new BlockedException(account.id(), block.reason());
        });
        String token = tokenIssuer.issue(
                account.id(), account.signInNumber(), account.status(), account.roles(), clock.instant());
        return new SignedIn(AccountView.of(account), token);
    }

    private Optional<Account> findByEmail(String email) {
        try {
            return accountRepository.findByEmail(new EmailAddress(email));
        } catch (EmailNotValidException noSuchEmail) {
            return Optional.empty();
        }
    }
}
