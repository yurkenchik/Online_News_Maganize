package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.result.AccountView;
import com.onlinenewsmagazine.accounts.application.result.SignedIn;
import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.port.PasswordHasher;
import com.onlinenewsmagazine.accounts.domain.port.TokenIssuer;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.accounts.domain.vo.EmailAddress;
import java.time.Clock;
import org.springframework.stereotype.Service;

/** Recognises a returning person by their email and password, and gives their browser a token. */
@Service
public class SignIn {

    private final AccountRepository accounts;
    private final PasswordHasher passwords;
    private final TokenIssuer tokens;
    private final Clock clock;

    public SignIn(AccountRepository accounts, PasswordHasher passwords, TokenIssuer tokens, Clock clock) {
        this.accounts = accounts;
        this.passwords = passwords;
        this.tokens = tokens;
        this.clock = clock;
    }

    public SignedIn execute(String email, String password) {
        Account account = accounts.findByEmail(new EmailAddress(email))
                .filter(found -> passwords.matches(password, found.passwordHash()))
                .orElseThrow();
        String token =
                tokens.issue(account.id(), account.signInNumber(), account.status(), account.roles(), clock.instant());
        return new SignedIn(AccountView.of(account), token);
    }
}
