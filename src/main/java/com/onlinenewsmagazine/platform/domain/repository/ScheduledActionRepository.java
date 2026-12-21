package com.onlinenewsmagazine.platform.domain.repository;

import com.onlinenewsmagazine.platform.domain.entity.ScheduledAction;
import java.time.Instant;
import java.util.List;

/** Scheduled actions (system-design.md §7, Scheduling). */
public interface ScheduledActionRepository {

    List<ScheduledAction> findDue(Instant now);

    void save(ScheduledAction action);
}
