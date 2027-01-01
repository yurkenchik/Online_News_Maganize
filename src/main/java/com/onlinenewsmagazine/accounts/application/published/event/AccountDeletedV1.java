package com.onlinenewsmagazine.accounts.application.published.event;

import java.time.Instant;
import java.util.UUID;

/** Published event contract accounts.deleted, version 1: the ID and the time, no personal data (ACC-DEC-26). */
public record AccountDeletedV1(UUID accountId, Instant deletedAt) {

    public static final String TYPE = "accounts.deleted";
    public static final int VERSION = 1;
}
