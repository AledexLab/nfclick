package com.nfclick.operation.infrastructure.persistence.adapter;

import com.nfclick.operation.application.port.OperationOutbox;
import com.nfclick.operation.infrastructure.persistence.entity.OutboxEventEntity;
import com.nfclick.operation.infrastructure.persistence.springdata.OutboxEventJpaRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class OperationOutboxAdapter implements OperationOutbox {
    private final OutboxEventJpaRepository repository;

    public OperationOutboxAdapter(OutboxEventJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(String eventId, String eventType, String payload, Instant createdAt) {
        repository.save(new OutboxEventEntity(eventId, eventType, payload, createdAt));
    }
}
