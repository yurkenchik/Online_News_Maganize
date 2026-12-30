package com.onlinenewsmagazine.platform.infrastructure.vendors.nimbus;

import com.nimbusds.jwt.JWTClaimsSet;
import com.onlinenewsmagazine.platform.domain.port.TokenVerifier;
import com.onlinenewsmagazine.platform.domain.vo.VerifiedToken;
import com.onlinenewsmagazine.shared.AccountId;
import java.text.ParseException;
import java.time.Clock;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

/** Accepts only a sign-in token this server signed and that is still within its 24 hours (ACC-DEC-28). */
public final class JwtTokenVerifier implements TokenVerifier {

    private final SignedClaims signedClaims;
    private final Clock clock;

    public JwtTokenVerifier(byte[] key, Clock clock) {
        this.signedClaims = new SignedClaims(key, "sign-in");
        this.clock = clock;
    }

    @Override
    public Optional<VerifiedToken> verify(String token) {
        return signedClaims.read(token).filter(this::stillValid).map(JwtTokenVerifier::toVerified);
    }

    private boolean stillValid(JWTClaimsSet read) {
        return read.getExpirationTime() != null && read.getExpirationTime().after(Date.from(clock.instant()));
    }

    private static VerifiedToken toVerified(JWTClaimsSet read) {
        try {
            return new VerifiedToken(
                    new AccountId(UUID.fromString(read.getSubject())), read.getLongClaim("signInNumber"));
        } catch (ParseException broken) {
            throw new IllegalStateException("A token this server signed has no sign-in number", broken);
        }
    }
}
