package com.onlinenewsmagazine.accounts.presentation;

/** The answer to the first-password offer; the other answer is setting a new password. */
record FirstPasswordAnswer(Choice answer) {

    enum Choice {
        KEEP
    }
}
