package com.onlinenewsmagazine.accounts.application.command;

import com.onlinenewsmagazine.shared.Actor;

/** Whose account an Administrator looks for. */
public record FindAccountByEmailQuery(String email, Actor actor) {}
