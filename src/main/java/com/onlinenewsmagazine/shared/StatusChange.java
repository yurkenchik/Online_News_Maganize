package com.onlinenewsmagazine.shared;

import java.time.Instant;
import java.util.Optional;

/**
 * One entry of an aggregate's append-only status history, saved with the transition (NEWS-DEC-65). A first
 * status has no "from"; a change the system made by itself has no actor (ACC-FR-01).
 */
public record StatusChange<S>(
        Optional<S> from, S to, Instant at, Optional<AccountId> actor, Optional<String> reason, RequestId requestId) {}
