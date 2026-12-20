package com.onlinenewsmagazine.platform.application.published;

import com.onlinenewsmagazine.platform.domain.vo.DomainEventEnvelope;

/**
 * Published: a module's outbox adapter appends its aggregate's events in the same transaction as the change
 * (NEWS-DEC-64, ARC-103).
 */
public interface OutboxWriter {

    void append(String moduleStore, DomainEventEnvelope event);
}
