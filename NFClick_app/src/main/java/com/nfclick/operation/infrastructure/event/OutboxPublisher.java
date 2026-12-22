package com.nfclick.operation.infrastructure.event;

import com.nfclick.operation.infrastructure.persistence.entity.OutboxEventEntity;
import com.nfclick.operation.infrastructure.persistence.springdata.OutboxEventJpaRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class OutboxPublisher {
    private final OutboxEventJpaRepository outbox;
    private final RabbitTemplate rabbitTemplate;

    public OutboxPublisher(OutboxEventJpaRepository outbox, RabbitTemplate rabbitTemplate) {
        this.outbox = outbox;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedDelay = 500)
    public void publishPending() {
        for (OutboxEventEntity event : outbox.findTop100ByPublishedAtIsNullOrderByCreatedAtAsc()) {
            try {
                rabbitTemplate.convertAndSend(RabbitEventConfiguration.EXCHANGE, "operation.executed", event.getPayload());
                event.markPublished(Instant.now());
                outbox.save(event);
            } catch (RuntimeException ex) {
                event.incrementAttempts();
                outbox.save(event);
            }
        }
    }
}
