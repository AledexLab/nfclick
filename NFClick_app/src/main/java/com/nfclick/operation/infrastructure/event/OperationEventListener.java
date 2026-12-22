package com.nfclick.operation.infrastructure.event;

import com.nfclick.operation.infrastructure.persistence.entity.ProcessedEventEntity;
import com.nfclick.operation.infrastructure.persistence.springdata.ProcessedEventJpaRepository;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class OperationEventListener {
    private static final Pattern EVENT_ID = Pattern.compile("\"eventId\":\"([^\"]+)\"");
    private final ProcessedEventJpaRepository processedEvents;

    public OperationEventListener(ProcessedEventJpaRepository processedEvents) {
        this.processedEvents = processedEvents;
    }

    @RabbitListener(queues = RabbitEventConfiguration.ANALYTICS_QUEUE)
    @Transactional
    public void onOperationExecuted(String payload) {
        Matcher matcher = EVENT_ID.matcher(payload == null ? "" : payload);
        if (!matcher.find()) {
            throw new AmqpRejectAndDontRequeueException("OperationExecuted event has no eventId");
        }
        String eventId = matcher.group(1);
        if (processedEvents.existsById(eventId)) {
            return;
        }
        processedEvents.save(new ProcessedEventEntity(eventId, Instant.now()));
    }
}
