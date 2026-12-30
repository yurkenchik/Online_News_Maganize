package com.onlinenewsmagazine.platform.application.usecase;

import com.onlinenewsmagazine.platform.application.command.AuthenticateRequestCommand;
import com.onlinenewsmagazine.platform.application.result.EdgeDecision;
import com.onlinenewsmagazine.platform.application.result.EdgeOutcome;
import com.onlinenewsmagazine.platform.domain.port.AccountStandingSource;
import com.onlinenewsmagazine.platform.domain.port.BlockMarkSeal;
import com.onlinenewsmagazine.platform.domain.port.TokenVerifier;
import com.onlinenewsmagazine.platform.domain.vo.AccountStanding;
import com.onlinenewsmagazine.platform.domain.vo.VerifiedToken;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.Actor;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Decides who is asking: the token says who, Accounts says what they may do right now (NEWS-DEC-62). */
@Service
public class AuthenticateRequestUseCase {

    private final TokenVerifier tokenVerifier;
    private final BlockMarkSeal blockMarkSeal;
    private final AccountStandingSource accountStandingSource;

    public AuthenticateRequestUseCase(
            TokenVerifier tokenVerifier, BlockMarkSeal blockMarkSeal, AccountStandingSource accountStandingSource) {
        this.tokenVerifier = tokenVerifier;
        this.blockMarkSeal = blockMarkSeal;
        this.accountStandingSource = accountStandingSource;
    }

    /** ACC-BR-08: a block mark counts first, whatever else was sent; once its account is gone, only the token counts. */
    public EdgeOutcome execute(AuthenticateRequestCommand command) {
        Optional<AccountId> marked = command.blockMark().flatMap(blockMarkSeal::open);
        Optional<AccountStanding> stillBlocked =
                marked.flatMap(accountStandingSource::standingOf).filter(AccountStanding::blocked);
        return stillBlocked
                .map(standing -> new EdgeOutcome(blocked(standing), false))
                .orElseGet(() -> new EdgeOutcome(decide(command.token()), marked.isPresent()));
    }

    private EdgeDecision decide(Optional<String> token) {
        return token.flatMap(tokenVerifier::verify).map(this::decide).orElseGet(EdgeDecision.Visitor::new);
    }

    private EdgeDecision decide(VerifiedToken token) {
        return accountStandingSource
                .standingOf(token.accountId())
                .map(standing -> decide(standing, token))
                .orElseGet(EdgeDecision.SignedOutElsewhere::new);
    }

    private static EdgeDecision decide(AccountStanding standing, VerifiedToken token) {
        if (standing.blocked()) {
            return blocked(standing);
        }
        return standing.signInNumber() == token.signInNumber()
                ? new EdgeDecision.Person(actorOf(standing))
                : new EdgeDecision.SignedOutElsewhere();
    }

    private static EdgeDecision blocked(AccountStanding standing) {
        return new EdgeDecision.Blocked(
                standing.accountId(), standing.blockReason().orElse(""));
    }

    private static Actor actorOf(AccountStanding standing) {
        return new Actor(standing.accountId(), standing.roles(), standing.administratorLevel());
    }
}
