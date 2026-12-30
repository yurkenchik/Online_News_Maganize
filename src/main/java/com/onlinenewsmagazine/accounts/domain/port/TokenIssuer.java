package com.onlinenewsmagazine.accounts.domain.port;

import com.onlinenewsmagazine.accounts.domain.enums.AccountStatus;
import com.onlinenewsmagazine.accounts.domain.vo.SignInNumber;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.Role;
import java.time.Instant;
import java.util.Set;

/**
 * Issues the one JWT living 24 hours: identity and sign-in number first, then status and roles for the client
 * (Q-D8, Q-D10, ACC-DEC-25).
 */
public interface TokenIssuer {

    String issue(
            AccountId accountId, SignInNumber signInNumber, AccountStatus status, Set<Role> roles, Instant issuedAt);
}
