package com.onlinenewsmagazine.platform.application.published;

import com.onlinenewsmagazine.shared.AccountId;

/**
 * Published: the Set-Cookie values the edge check later reads back, so their names and protection are decided in
 * one place (ACC-DEC-28, ACC-DEC-29).
 */
public interface EdgeCookies {

    String TOKEN = "magazine_token";
    String BLOCK_MARK = "magazine_block";

    String signedIn(String token);

    String signedOut();

    String blocked(AccountId accountId);

    String blockEnded();
}
