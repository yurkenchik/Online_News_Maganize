package com.onlinenewsmagazine.accounts.infrastructure.vendors.nimbus;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.onlinenewsmagazine.accounts.domain.enums.AccountStatus;
import com.onlinenewsmagazine.accounts.domain.port.TokenIssuer;
import com.onlinenewsmagazine.accounts.domain.vo.SignInNumber;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.Role;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Set;

/** Signs the sign-in token the edge check accepts for 24 hours (ACC-DEC-28). */
public final class JwtTokenIssuer implements TokenIssuer {

    private static final Duration LIFETIME = Duration.ofHours(24);

    private final byte[] key;

    public JwtTokenIssuer(byte[] key) {
        this.key = key.clone();
    }

    @Override
    public String issue(
            AccountId accountId, SignInNumber signInNumber, AccountStatus status, Set<Role> roles, Instant issuedAt) {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .claim("use", "sign-in")
                .subject(accountId.value().toString())
                .claim("signInNumber", signInNumber.value())
                .claim("status", status.name())
                .claim("roles", roles.stream().map(Role::name).sorted().toList())
                .issueTime(Date.from(issuedAt))
                .expirationTime(Date.from(issuedAt.plus(LIFETIME)))
                .build();
        try {
            SignedJWT token = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
            token.sign(new MACSigner(key));
            return token.serialize();
        } catch (JOSEException failure) {
            throw new IllegalStateException("The signing key can't be used", failure);
        }
    }
}
