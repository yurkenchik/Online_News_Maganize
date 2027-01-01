package com.onlinenewsmagazine.support;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** The one faked seam (system-design.md §6): a test moves three months instead of waiting for them. */
public final class AdjustableClock extends Clock {

    private volatile Instant fixedAt;

    public void setTo(Instant instant) {
        fixedAt = instant;
    }

    public void followRealTime() {
        fixedAt = null;
    }

    @Override
    public Instant instant() {
        Instant fixed = fixedAt;
        return fixed == null ? Instant.now() : fixed;
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }
}
