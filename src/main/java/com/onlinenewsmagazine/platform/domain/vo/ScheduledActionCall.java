package com.onlinenewsmagazine.platform.domain.vo;

import java.time.Instant;

/** A due scheduled action handed to the handler that owns its kind (system-design.md §7, Scheduling). */
public record ScheduledActionCall(String actionId, String kind, Instant dueAt, String payload) {}
