package com.onlinenewsmagazine.accounts.infrastructure;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinenewsmagazine.accounts.application.published.event.AccountCreatedV1;
import com.onlinenewsmagazine.accounts.application.published.event.AccountDeletedV1;
import com.onlinenewsmagazine.accounts.domain.event.AccountCreated;
import com.onlinenewsmagazine.accounts.domain.event.AccountDeleted;
import com.onlinenewsmagazine.accounts.domain.event.AccountEvent;
import com.onlinenewsmagazine.accounts.domain.port.AccountEvents;
import com.onlinenewsmagazine.platform.application.published.EventPublisher;
import com.onlinenewsmagazine.platform.domain.vo.DomainEventEnvelope;
import com.onlinenewsmagazine.shared.IdGenerator;
import com.onlinenewsmagazine.shared.Role;
import java.time.Instant;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** Turns what happened in Accounts into its published event contracts. */
public final class AccountEventsAdapter implements AccountEvents {

    private final EventPublisher publisher;
    private final IdGenerator ids;
    private final ObjectMapper json;

    public AccountEventsAdapter(EventPublisher publisher, IdGenerator ids, ObjectMapper json) {
        this.publisher = publisher;
        this.ids = ids;
        this.json = json;
    }

    @Override
    public void raise(AccountEvent event) {
        switch (event) {
            case AccountCreated created -> publish(
                    AccountCreatedV1.TYPE,
                    AccountCreatedV1.VERSION,
                    created.createdAt(),
                    new AccountCreatedV1(
                            created.accountId().value(),
                            created.roles().stream().map(Role::name).collect(Collectors.toCollection(TreeSet::new)),
                            created.createdAt()));
            case AccountDeleted deleted -> publish(
                    AccountDeletedV1.TYPE,
                    AccountDeletedV1.VERSION,
                    deleted.deletedAt(),
                    new AccountDeletedV1(deleted.accountId().value(), deleted.deletedAt()));
        }
    }

    private void publish(String type, int version, Instant occurredAt, Object contract) {
        try {
            publisher.publish(new DomainEventEnvelope(
                    ids.newId().toString(), type, version, occurredAt, json.writeValueAsString(contract)));
        } catch (JsonProcessingException impossible) {
            throw new IllegalStateException("The event " + type + " can't be written as JSON", impossible);
        }
    }
}
