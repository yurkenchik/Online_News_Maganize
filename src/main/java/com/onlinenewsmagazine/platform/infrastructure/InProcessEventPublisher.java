package com.onlinenewsmagazine.platform.infrastructure;

import com.onlinenewsmagazine.platform.application.published.EventPublisher;
import com.onlinenewsmagazine.platform.domain.port.DomainEventReceiver;
import com.onlinenewsmagazine.platform.domain.vo.DomainEventEnvelope;
import com.onlinenewsmagazine.shared.OperationLog;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/** Hands events over inside this server, after the sender's change is saved (NEWS-DEC-77). */
public final class InProcessEventPublisher implements EventPublisher {

    private final Supplier<List<DomainEventReceiver>> receivers;
    private final TransactionTemplate ownTransaction;
    private final OperationLog log;

    /** The receivers are asked for at each event, so a receiver may itself depend on the sender's module. */
    public InProcessEventPublisher(
            Supplier<List<DomainEventReceiver>> receivers, PlatformTransactionManager transactions, OperationLog log) {
        this.receivers = receivers;
        this.log = log;
        // The sender's transaction is over but still attached to the thread: joining it would lose the changes.
        this.ownTransaction = new TransactionTemplate(transactions);
        this.ownTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Override
    public void publish(DomainEventEnvelope event) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            handOver(event);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                handOver(event);
            }
        });
    }

    private void handOver(DomainEventEnvelope event) {
        receivers.get().stream()
                .filter(receiver -> receiver.handledEventTypes().contains(event.eventType()))
                .forEach(receiver -> handOver(event, receiver));
    }

    private void handOver(DomainEventEnvelope event, DomainEventReceiver receiver) {
        try {
            ownTransaction.executeWithoutResult(transaction -> receiver.receive(event));
        } catch (RuntimeException failure) {
            log.error(
                    "A module failed to handle an event",
                    Map.of(
                            "receiver", receiver.name(),
                            "eventType", event.eventType(),
                            "eventId", event.eventId(),
                            "failure", String.valueOf(failure.getMessage())));
        }
    }
}
