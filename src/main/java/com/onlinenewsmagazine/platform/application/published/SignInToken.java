package com.onlinenewsmagazine.platform.application.published;

import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.Role;
import java.time.Instant;
import java.util.Set;

/** What a sign-in token says: whose it is and under which sign-in number; status and roles are for the client. */
public record SignInToken(AccountId accountId, long signInNumber, String status, Set<Role> roles, Instant issuedAt) {

    public SignInToken {
        roles = Set.copyOf(roles);
    }
}
