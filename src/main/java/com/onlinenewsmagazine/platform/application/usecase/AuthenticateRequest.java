package com.onlinenewsmagazine.platform.application.usecase;

import com.onlinenewsmagazine.platform.application.result.EdgeDecision;
import com.onlinenewsmagazine.platform.domain.port.AccountStandingSource;
import com.onlinenewsmagazine.platform.domain.port.TokenVerifier;
import com.onlinenewsmagazine.platform.domain.vo.AccountStanding;
import com.onlinenewsmagazine.platform.domain.vo.VerifiedToken;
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

    public EdgeDecision execute(Optional<String> token) {
        return token.flatMap(tokens::verify).map(this::decide).orElseGet(EdgeDecision.Visitor::new);
    }

    private EdgeDecision decide(VerifiedToken token) {
        return accounts.standingOf(token.accountId())
                .map(standing -> decide(standing, token))
                .orElseGet(EdgeDecision.SignedOutElsewhere::new);
    }

    private static EdgeDecision decide(AccountStanding standing, VerifiedToken token) {
        if (standing.blocked()) {
            return new EdgeDecision.Blocked(standing.blockReason().orElse(""));
        }
        return standing.signInNumber() == token.signInNumber()
                ? new EdgeDecision.Person(actorOf(standing))
                : new EdgeDecision.SignedOutElsewhere();
    }

    private static Actor actorOf(AccountStanding standing) {
        return new Actor(standing.accountId(), standing.roles(), standing.administratorLevel());
    }
}
