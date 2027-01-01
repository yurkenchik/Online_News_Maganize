package com.onlinenewsmagazine.platform.application.result;

import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.Actor;

/** What the one check at the edge decided about a request (ARCHITECTURE.md §4). */
public sealed interface EdgeDecision {

    /** Nobody is signed in; the request goes on without a person. */
    record Visitor() implements EdgeDecision {}

    /** The request goes on as this person. */
    record Person(Actor actor) implements EdgeDecision {}

    /** A blocked person: all they get is the reason (NEWS-DEC-48). */
    record Blocked(AccountId accountId, String reason) implements EdgeDecision {}

    /** The token no longer opens anything: the account is gone, or its password changed elsewhere (ACC-DEC-25). */
    record SignedOutElsewhere() implements EdgeDecision {}
}
