package com.onlinenewsmagazine.platform.application.published;

import java.time.Instant;

/** Published: modules schedule and cancel actions due at a set time (system-design.md §7, Scheduling). */
public interface ScheduledActions {

    String schedule(String kind, Instant dueAt, String payload);

    void cancel(String actionId);
}
