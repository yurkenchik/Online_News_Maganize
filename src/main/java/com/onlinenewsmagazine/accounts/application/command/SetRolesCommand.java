package com.onlinenewsmagazine.accounts.application.command;

import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.Actor;
import com.onlinenewsmagazine.shared.Role;
import java.util.Set;

/** Exactly the roles a person holds from now on, and who decided it. */
public record SetRolesCommand(AccountId accountId, Set<Role> roles, Actor actor) {}
