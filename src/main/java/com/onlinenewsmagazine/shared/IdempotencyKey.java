package com.onlinenewsmagazine.shared;

/** The Idempotency-Key of a state-changing request, kept for 24 hours (system-design.md §7). */
public record IdempotencyKey(String value) {}
