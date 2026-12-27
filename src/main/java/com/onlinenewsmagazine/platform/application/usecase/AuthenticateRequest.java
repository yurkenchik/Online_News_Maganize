package com.onlinenewsmagazine.platform.application.usecase;

import com.onlinenewsmagazine.platform.domain.port.AccountStandingSource;
import com.onlinenewsmagazine.platform.domain.port.TokenVerifier;
import com.onlinenewsmagazine.shared.Actor;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Decides who is asking: the token says who, Accounts says what they may do right now (NEWS-DEC-62). */
@Service
public class AuthenticateRequest {

    private final TokenVerifier tokens;
    private final AccountStandingSource accounts;

    public AuthenticateRequest(TokenVerifier tokens, AccountStandingSource accounts) {
        this.tokens = tokens;
        this.accounts = accounts;
    }

    public Optional<Actor> execute(String token) {
        return tokens.verify(token)
                .flatMap(verified -> accounts.standingOf(verified.accountId()))
                .map(standing -> new Actor(standing.accountId(), standing.roles(), standing.administratorLevel()));
    }
}
