package com.onlinenewsmagazine.platform.application.published;

import com.onlinenewsmagazine.platform.domain.vo.DomainEventEnvelope;

/**
 * Published: a module's outbox adapter appends its aggregate's events in the same transaction as the change
 * (NEWS-DEC-64, ARC-103). Each module gets its own writer, bound to its own store by the composition root.
 */
public interface OutboxWriter {

    void append(DomainEventEnvelope event);
}
