package com.onlinenewsmagazine.accounts.infrastructure;

import com.onlinenewsmagazine.accounts.domain.enums.AccountStatus;
import com.onlinenewsmagazine.accounts.domain.port.TokenIssuer;
import com.onlinenewsmagazine.accounts.domain.vo.SignInNumber;
import com.onlinenewsmagazine.platform.application.published.SignInToken;
import com.onlinenewsmagazine.platform.application.published.SignInTokenSigner;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.Role;
import java.time.Instant;
import java.util.Set;

/** Has platform sign the sign-in token: the one that checks it also decides how it looks. */
public final class TokenIssuerAdapter implements TokenIssuer {

    private final SignInTokenSigner signInTokenSigner;

    public TokenIssuerAdapter(SignInTokenSigner signInTokenSigner) {
        this.signInTokenSigner = signInTokenSigner;
    }

    @Override
    public String issue(
            AccountId accountId, SignInNumber signInNumber, AccountStatus status, Set<Role> roles, Instant issuedAt) {
        return signInTokenSigner.sign(new SignInToken(accountId, signInNumber.value(), status.name(), roles, issuedAt));
    }
}
