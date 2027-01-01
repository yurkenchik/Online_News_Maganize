package com.onlinenewsmagazine.platform.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import com.onlinenewsmagazine.platform.domain.port.DomainEventReceiver;
import com.onlinenewsmagazine.platform.domain.vo.DomainEventEnvelope;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

/** NEWS-DEC-77: receivers act after the sender's change is saved, and never at the sender's expense. */
class InProcessEventPublisherTest {

    @Test
    void an_event_arrives_even_when_the_sender_holds_the_last_connection() throws InterruptedException {
        OneConnection oneConnection = new OneConnection();
        Recorder recorder = new Recorder();
        InProcessEventPublisher publisher =
                new InProcessEventPublisher(() -> List.of(recorder), oneConnection, new OperationLogAdapter());

        new TransactionTemplate(oneConnection).executeWithoutResult(sending -> {
            publisher.publish(event("1"));
            publisher.publish(event("2"));
        });

        assertThat(recorder.received.poll(5, TimeUnit.SECONDS)).isEqualTo(event("1"));
        assertThat(recorder.received.poll(5, TimeUnit.SECONDS)).isEqualTo(event("2"));
    }

    private static DomainEventEnvelope event(String id) {
        return new DomainEventEnvelope(id, "test.happened", 1, Instant.EPOCH, "{}");
    }

    private static final class Recorder implements DomainEventReceiver {

        private final BlockingQueue<DomainEventEnvelope> received = new LinkedBlockingQueue<>();

        @Override
        public String name() {
            return "recorder";
        }

        @Override
        public Set<String> handledEventTypes() {
            return Set.of("test.happened");
        }

        @Override
        public void receive(DomainEventEnvelope event) {
            received.add(event);
        }
    }

    /** A database with a single connection: a second transaction waits a second for it, then gives up. */
    private static final class OneConnection extends AbstractPlatformTransactionManager {

        private final transient Semaphore free = new Semaphore(1);
        private final transient ThreadLocal<Boolean> open = ThreadLocal.withInitial(() -> false);

        @Override
        protected Object doGetTransaction() {
            return new Object();
        }

        @Override
        protected boolean isExistingTransaction(Object transaction) {
            return open.get();
        }

        @Override
        protected Object doSuspend(Object transaction) {
            open.set(false);
            return new Object();
        }

        @Override
        protected void doResume(Object transaction, Object suspended) {
            open.set(true);
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) {
            try {
                if (!free.tryAcquire(1, TimeUnit.SECONDS)) {
                    throw new CannotCreateTransactionException("No connection is free");
                }
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new CannotCreateTransactionException("Interrupted", interrupted);
            }
            open.set(true);
        }

        @Override
        protected void doCommit(DefaultTransactionStatus status) {}

        @Override
        protected void doRollback(DefaultTransactionStatus status) {}

        @Override
        protected void doCleanupAfterCompletion(Object transaction) {
            open.set(false);
            free.release();
        }
    }
}
