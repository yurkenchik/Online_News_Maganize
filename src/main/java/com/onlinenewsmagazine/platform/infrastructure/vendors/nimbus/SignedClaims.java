package com.onlinenewsmagazine.platform.infrastructure.vendors.nimbus;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.text.ParseException;
import java.util.Optional;

/** Signs and checks claims with the server's one key; each kind says what it is for, so none passes as another. */
final class SignedClaims {

    private static final String PURPOSE = "use";

    private final byte[] key;
    private final String purpose;

    SignedClaims(byte[] key, String purpose) {
        this.key = key.clone();
        this.purpose = purpose;
    }

    String sign(JWTClaimsSet claims) {
        try {
            SignedJWT jwt = new SignedJWT(
                    new JWSHeader(JWSAlgorithm.HS256),
                    new JWTClaimsSet.Builder(claims).claim(PURPOSE, purpose).build());
            jwt.sign(new MACSigner(key));
            return jwt.serialize();
        } catch (JOSEException failure) {
            throw new IllegalStateException("The signing key can't be used", failure);
        }
    }

    Optional<JWTClaimsSet> read(String signed) {
        try {
            SignedJWT jwt = SignedJWT.parse(signed);
            boolean genuine =
                    JWSAlgorithm.HS256.equals(jwt.getHeader().getAlgorithm()) && jwt.verify(new MACVerifier(key));
            JWTClaimsSet claims = jwt.getJWTClaimsSet();
            return genuine && purpose.equals(claims.getStringClaim(PURPOSE)) ? Optional.of(claims) : Optional.empty();
        } catch (ParseException | JOSEException notOurs) {
            return Optional.empty();
        }
    }
}
