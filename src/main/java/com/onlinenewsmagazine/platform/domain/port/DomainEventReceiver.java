package com.onlinenewsmagazine.platform.domain.port;

import com.onlinenewsmagazine.platform.domain.vo.DomainEventEnvelope;
import java.util.Set;

/**
 * SPI: a receiving use-case declares the event types it handles and is registered by them (ARC-106). It must be
 * idempotent by event ID (ARC-105, NEWS-DEC-64).
 */
public interface DomainEventReceiver {

    String name();

    Set<String> handledEventTypes();

    void receive(DomainEventEnvelope event);
}
