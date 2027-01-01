package com.onlinenewsmagazine.accounts.presentation;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

/** The answer to the first-password offer; the other answer is setting a new password. */
record FirstPasswordOfferRequest(@JsonSetter(nulls = Nulls.FAIL) Choice answer) {

    enum Choice {
        KEEP
    }
}
