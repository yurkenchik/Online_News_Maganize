package com.onlinenewsmagazine.platform.infrastructure.vendors.nimbus;

import com.nimbusds.jwt.JWTClaimsSet;
import com.onlinenewsmagazine.platform.application.published.SignInToken;
import com.onlinenewsmagazine.platform.application.published.SignInTokenSigner;
import com.onlinenewsmagazine.platform.domain.port.TokenVerifier;
import com.onlinenewsmagazine.platform.domain.vo.VerifiedToken;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.Role;
import java.text.ParseException;
import java.time.Clock;
import java.time.Duration;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

/**
 * Writes and reads the sign-in token, so its format is known in one place. It accepts only a token this server signed
 * and that is still within its 24 hours (ACC-DEC-28).
 */
public final class JwtSignInTokenCodec implements TokenVerifier, SignInTokenSigner {

    private static final Duration LIFETIME = Duration.ofHours(24);
    private static final String SIGN_IN_NUMBER = "signInNumber";

    private final SignedClaims signedClaims;
    private final Clock clock;

    public JwtSignInTokenCodec(byte[] key, Clock clock) {
        this.signedClaims = new SignedClaims(key, "sign-in");
        this.clock = clock;
    }

    @Override
    public String sign(SignInToken token) {
        return signedClaims.sign(new JWTClaimsSet.Builder()
                .subject(token.accountId().value().toString())
                .claim(SIGN_IN_NUMBER, token.signInNumber())
                .claim("status", token.status())
                .claim("roles", token.roles().stream().map(Role::name).sorted().toList())
                .issueTime(Date.from(token.issuedAt()))
                .expirationTime(Date.from(token.issuedAt().plus(LIFETIME)))
                .build());
    }

    @Override
    public Optional<VerifiedToken> verify(String token) {
        return signedClaims.read(token).filter(this::stillValid).map(JwtSignInTokenCodec::toVerified);
    }

    private boolean stillValid(JWTClaimsSet read) {
        return read.getExpirationTime() != null && read.getExpirationTime().after(Date.from(clock.instant()));
    }

    private static VerifiedToken toVerified(JWTClaimsSet read) {
        try {
            return new VerifiedToken(
                    new AccountId(UUID.fromString(read.getSubject())), read.getLongClaim(SIGN_IN_NUMBER));
        } catch (ParseException broken) {
            throw new IllegalStateException("A token this server signed has no sign-in number", broken);
        }
    }
}
