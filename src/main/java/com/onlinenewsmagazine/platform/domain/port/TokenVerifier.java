package com.onlinenewsmagazine.platform.domain.port;

import com.onlinenewsmagazine.shared.AccountId;
import java.util.Optional;

/** Verifies a JWT and answers whose it is; status and roles are never trusted from it (NEWS-DEC-62). */
public interface TokenVerifier {

    Optional<AccountId> verify(String token);
}
