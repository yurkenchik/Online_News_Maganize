package com.onlinenewsmagazine.platform.infrastructure;

import com.onlinenewsmagazine.platform.application.published.EventPublisher;
import com.onlinenewsmagazine.platform.domain.port.DomainEventReceiver;
import com.onlinenewsmagazine.platform.domain.vo.DomainEventEnvelope;
import com.onlinenewsmagazine.shared.OperationLog;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Hands events over inside this server, after the sender's change is saved (NEWS-DEC-77). One thread of its own
 * delivers them in the order they were raised: the sender still holds its database connection at that moment, and
 * waiting for a second one there could leave every request waiting for the others.
 */
public final class InProcessEventPublisher implements EventPublisher, AutoCloseable {

    private static final Duration LAST_DELIVERIES = Duration.ofSeconds(10);

    private final Supplier<List<DomainEventReceiver>> domainEventReceivers;
    private final TransactionTemplate ownTransactionTemplate;
    private final OperationLog operationLog;
    private final ExecutorService deliveryExecutorService = Executors.newSingleThreadExecutor(
            Thread.ofPlatform().name("event-delivery").factory());

    /** The receivers are asked for at each event, so a receiver may itself depend on the sender's module. */
    public InProcessEventPublisher(
            Supplier<List<DomainEventReceiver>> domainEventReceivers,
            PlatformTransactionManager transactionManager,
            OperationLog operationLog) {
        this.domainEventReceivers = domainEventReceivers;
        this.operationLog = operationLog;
        this.ownTransactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Override
    public void publish(DomainEventEnvelope event) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            deliver(event);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                deliver(event);
            }
        });
    }

    /** Waits for the events already raised, so stopping the server doesn't lose them. */
    @Override
    public void close() {
        deliveryExecutorService.shutdown();
        try {
            if (!deliveryExecutorService.awaitTermination(LAST_DELIVERIES.toSeconds(), TimeUnit.SECONDS)) {
                operationLog.error("Events were left undelivered when the server stopped", Map.of());
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private void deliver(DomainEventEnvelope event) {
        deliveryExecutorService.execute(() -> handOver(event));
    }

    private void handOver(DomainEventEnvelope event) {
        domainEventReceivers.get().stream()
                .filter(receiver -> receiver.handledEventTypes().contains(event.eventType()))
                .forEach(receiver -> handOver(event, receiver));
    }

    private void handOver(DomainEventEnvelope event, DomainEventReceiver receiver) {
        try {
            ownTransactionTemplate.executeWithoutResult(transaction -> receiver.receive(event));
        } catch (RuntimeException failure) {
            operationLog.error(
                    "A module failed to handle an event",
                    Map.of(
                            "receiver", receiver.name(),
                            "eventType", event.eventType(),
                            "eventId", event.eventId(),
                            "failure", String.valueOf(failure.getMessage())));
        }
    }
}
