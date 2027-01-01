package com.onlinenewsmagazine.accounts.domain.event;

import com.onlinenewsmagazine.shared.AccountId;
import java.time.Instant;

/** Raised by Account when its holder, or the system 3 months after a block, deletes it (ACC-DEC-26). */
public record AccountDeleted(AccountId accountId, Instant deletedAt) implements AccountEvent {}
