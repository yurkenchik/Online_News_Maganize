package com.onlinenewsmagazine.support;

import static org.awaitility.Awaitility.await;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinenewsmagazine.platform.domain.port.DomainEventReceiver;
import com.onlinenewsmagazine.platform.domain.vo.DomainEventEnvelope;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/** Stands in for the other modules: it keeps every event Accounts raises. */
public final class ReceivedEvents implements DomainEventReceiver {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final List<DomainEventEnvelope> received = new CopyOnWriteArrayList<>();

    @Override
    public String name() {
        return "test-recorder";
    }

    @Override
    public Set<String> handledEventTypes() {
        return Set.of("accounts.created", "accounts.deleted");
    }

    @Override
    public void receive(DomainEventEnvelope event) {
        received.add(event);
    }

    public List<DomainEventEnvelope> of(String type, String accountId) {
        return received.stream()
                .filter(event -> event.eventType().equals(type))
                .filter(event -> payload(event).path("accountId").asText().equals(accountId))
                .toList();
    }

    /** Events arrive a moment after the answer: waits for the first one, then answers all there are. */
    public List<DomainEventEnvelope> awaitOf(String type, String accountId) {
        await().atMost(Duration.ofSeconds(5)).until(() -> !of(type, accountId).isEmpty());
        return of(type, accountId);
    }

    public int count() {
        return received.size();
    }

    public static JsonNode payload(DomainEventEnvelope event) {
        try {
            return OBJECT_MAPPER.readTree(event.payload());
        } catch (com.fasterxml.jackson.core.JsonProcessingException broken) {
            throw new IllegalStateException(broken);
        }
    }

    /** A module that always fails; it is asked before the recorder and must harm nobody. */
    public static final class BrokenReceiver implements DomainEventReceiver {

        @Override
        public String name() {
            return "test-broken";
        }

        @Override
        public Set<String> handledEventTypes() {
            return Set.of("accounts.created", "accounts.deleted");
        }

        @Override
        public void receive(DomainEventEnvelope event) {
            throw new IllegalStateException("This module is broken");
        }
    }
}
