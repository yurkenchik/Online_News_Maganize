package com.onlinenewsmagazine.platform.domain.port;

import com.onlinenewsmagazine.platform.domain.vo.VerifiedToken;
import java.util.Optional;

/**
 * Verifies a JWT and answers whose it is and under which sign-in number it was issued; status and roles are
 * never trusted from it (NEWS-DEC-62, ACC-DEC-25).
 */
public interface TokenVerifier {

    Optional<VerifiedToken> verify(String token);
}
