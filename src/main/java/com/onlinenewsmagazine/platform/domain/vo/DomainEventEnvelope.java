package com.onlinenewsmagazine.platform.domain.vo;

import java.time.Instant;

/** An event on its way from the module that raised it to its receivers (NEWS-DEC-75). */
public record DomainEventEnvelope(String eventId, String eventType, int version, Instant occurredAt, String payload) {}
