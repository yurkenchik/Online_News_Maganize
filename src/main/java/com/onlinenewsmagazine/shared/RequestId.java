package com.onlinenewsmagazine.shared;

/** The X-Request-Id that traces one request through the logs (system-design.md §7). */
public record RequestId(String value) {}
