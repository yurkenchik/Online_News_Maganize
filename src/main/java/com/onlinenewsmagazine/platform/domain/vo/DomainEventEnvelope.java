package com.onlinenewsmagazine.platform.domain.vo;

import java.time.Instant;

/** An event as the outbox stores and the dispatcher delivers it (NEWS-DEC-64). */
public record DomainEventEnvelope(String eventId, String eventType, int version, Instant occurredAt, String payload) {}
