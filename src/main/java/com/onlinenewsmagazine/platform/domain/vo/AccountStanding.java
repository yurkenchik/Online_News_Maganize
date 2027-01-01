package com.onlinenewsmagazine.platform.domain.vo;

import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.AdministratorLevel;
import com.onlinenewsmagazine.shared.Role;
import java.util.Optional;
import java.util.Set;

/** What the edge check needs about a signed-in person, read fresh on every request (NEWS-DEC-62). */
public record AccountStanding(
        AccountId accountId,
        boolean blocked,
        Optional<String> blockReason,
        Set<Role> roles,
        long signInNumber,
        Optional<AdministratorLevel> administratorLevel) {}
