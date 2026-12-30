package com.onlinenewsmagazine.platform.infrastructure;

import com.onlinenewsmagazine.platform.application.published.EdgeCookies;
import com.onlinenewsmagazine.platform.domain.port.BlockMarkSeal;
import com.onlinenewsmagazine.shared.AccountId;
import java.time.Duration;
import org.springframework.http.ResponseCookie;

/** Page scripts can't read these cookies, and other sites can't use them (ACC-DEC-28). */
public final class EdgeCookiesAdapter implements EdgeCookies {

    private static final Duration ONE_DAY = Duration.ofHours(24);
    private static final Duration TEN_YEARS = Duration.ofDays(3650);

    private final BlockMarkSeal blockMarkSeal;
    private final boolean httpsOnly;

    public EdgeCookiesAdapter(BlockMarkSeal blockMarkSeal, boolean httpsOnly) {
        this.blockMarkSeal = blockMarkSeal;
        this.httpsOnly = httpsOnly;
    }

    @Override
    public String signedIn(String token) {
        return cookie(TOKEN, token, ONE_DAY);
    }

    @Override
    public String signedOut() {
        return cookie(TOKEN, "", Duration.ZERO);
    }

    @Override
    public String blocked(AccountId accountId) {
        return cookie(BLOCK_MARK, blockMarkSeal.seal(accountId), TEN_YEARS);
    }

    @Override
    public String blockEnded() {
        return cookie(BLOCK_MARK, "", Duration.ZERO);
    }

    private String cookie(String name, String value, Duration lifetime) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(httpsOnly)
                .sameSite("Strict")
                .path("/")
                .maxAge(lifetime)
                .build()
                .toString();
    }
}
