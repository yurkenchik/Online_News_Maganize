package com.onlinenewsmagazine.platform.domain.port;

import java.util.Map;

/** Raises an alarm: in CloudWatch when live, an ERROR log entry locally (system-design.md §7). */
public interface AlarmSignal {

    void raise(String title, Map<String, Object> details);
}
