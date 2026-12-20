package com.onlinenewsmagazine.platform.domain.entity;

/**
 * A kept Idempotency-Key with its response, for 24 hours (system-design.md §7). Behaviour arrives test-first.
 */
public final class IdempotencyRecord {

    private IdempotencyRecord() {}
}
