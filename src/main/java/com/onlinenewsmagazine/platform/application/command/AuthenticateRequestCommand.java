package com.onlinenewsmagazine.platform.application.command;

import java.util.Optional;

/** What the browser sent along: the sign-in token and the block mark; it never shows itself in a log. */
public record AuthenticateRequestCommand(Optional<String> token, Optional<String> blockMark) {

    @Override
    public String toString() {
        return "AuthenticateRequestCommand[hidden]";
    }
}
