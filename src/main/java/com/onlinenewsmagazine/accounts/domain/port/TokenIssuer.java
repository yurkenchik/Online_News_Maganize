package com.onlinenewsmagazine.accounts.domain.port;

import com.onlinenewsmagazine.accounts.domain.enums.AccountStatus;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.Role;
import java.time.Instant;
import java.util.Set;

/** Issues the one JWT living 24 hours: identity first, then status and roles for the client (Q-D8, Q-D10). */
public interface TokenIssuer {

    String issue(AccountId accountId, AccountStatus status, Set<Role> roles, Instant issuedAt);
}
