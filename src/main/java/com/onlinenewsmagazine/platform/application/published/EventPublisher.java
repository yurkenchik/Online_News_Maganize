package com.onlinenewsmagazine.platform.application.published;

import com.onlinenewsmagazine.platform.domain.vo.DomainEventEnvelope;

/**
 * Published: hands an event to its receivers after the sender's transaction commits. A failing receiver is
 * logged and never reaches the sender; nothing is stored or repeated (NEWS-DEC-75).
 */
public interface EventPublisher {

    void publish(DomainEventEnvelope event);
}
