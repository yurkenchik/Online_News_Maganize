package com.onlinenewsmagazine.shared;

import java.time.Instant;

/** One entry of an aggregate's append-only status history, saved with the transition (NEWS-DEC-65). */
public record StatusChange<S>(S from, S to, Instant at, AccountId actor, String reason, RequestId requestId) {}
