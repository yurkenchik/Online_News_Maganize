package com.onlinenewsmagazine.accounts.domain.event;

import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.Role;
import java.time.Instant;
import java.util.Set;

/** Raised by Account when it is created, by sign-up or by an Administrator (system-design.md §5). */
public record AccountCreated(AccountId accountId, Set<Role> roles, Instant createdAt) implements AccountEvent {}
