package com.onlinenewsmagazine.accounts.application.published.event;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/** Published event contract accounts.created, version 1: what User profile needs (system-design.md §5). */
public record AccountCreatedV1(UUID accountId, Set<String> roles, Instant createdAt) {

    public static final String TYPE = "accounts.created";
    public static final int VERSION = 1;
}
