package com.onlinenewsmagazine.platform.infrastructure.vendors.nimbus;

import com.nimbusds.jwt.JWTClaimsSet;
import com.onlinenewsmagazine.platform.domain.port.BlockMarkSeal;
import com.onlinenewsmagazine.shared.AccountId;
import java.util.Optional;
import java.util.UUID;

/** Signs the block mark, so a browser can't carry a mark this server did not give it (ACC-DEC-29). */
public final class JwtBlockMarkSeal implements BlockMarkSeal {

    private final SignedClaims signedClaims;

    public JwtBlockMarkSeal(byte[] key) {
        this.signedClaims = new SignedClaims(key, "block-mark");
    }

    @Override
    public String seal(AccountId accountId) {
        return signedClaims.sign(
                new JWTClaimsSet.Builder().subject(accountId.value().toString()).build());
    }

    @Override
    public Optional<AccountId> open(String mark) {
        return signedClaims.read(mark).map(read -> new AccountId(UUID.fromString(read.getSubject())));
    }
}
