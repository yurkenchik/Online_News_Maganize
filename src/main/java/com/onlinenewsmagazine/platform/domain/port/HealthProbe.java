package com.onlinenewsmagazine.platform.domain.port;

import com.onlinenewsmagazine.platform.domain.enums.HealthStatus;

/** One health check per component and external service, run every hour (system-design.md §7). */
public interface HealthProbe {

    String component();

    HealthStatus probe();
}
