package com.onlinenewsmagazine.accounts.application.command;

import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.Actor;

/** Whom to block, why, and who decided it. */
public record BlockAccountCommand(AccountId accountId, String reason, Actor actor) {}
