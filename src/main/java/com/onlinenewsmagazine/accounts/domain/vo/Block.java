package com.onlinenewsmagazine.accounts.domain.vo;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

/** A block and the day it ends in the account's deletion. */
public record Block(BlockReason reason, Instant at, LocalDate deleteOn) {

    private static final int MONTHS_UNTIL_DELETION = 3;

    /** ACC-DEC-23: the same day 3 months later, or the last day of a shorter month. */
    public static Block startingAt(Instant now, BlockReason reason) {
        return new Block(reason, now, now.atOffset(ZoneOffset.UTC).toLocalDate().plusMonths(MONTHS_UNTIL_DELETION));
    }

    public boolean isDueOn(LocalDate today) {
        return !today.isBefore(deleteOn);
    }
}
