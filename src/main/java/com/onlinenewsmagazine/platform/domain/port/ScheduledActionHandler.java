package com.onlinenewsmagazine.platform.domain.port;

import com.onlinenewsmagazine.platform.domain.vo.ScheduledActionCall;
import java.util.Set;

/** SPI: a scheduled use-case declares the action kinds it handles and is registered by them (ARC-106). */
public interface ScheduledActionHandler {

    Set<String> handledKinds();

    void handle(ScheduledActionCall call);
}
