package com.onlinenewsmagazine.shared;

import java.util.Optional;
import java.util.Set;

/**
 * Who performs a command, carried on the command itself and never read from a global (ARC-077, NEWS-DEC-62).
 */
public record Actor(AccountId accountId, Set<Role> roles, Optional<AdministratorLevel> administratorLevel) {}
