package com.nfclick.operation.infrastructure.event;

import com.nfclick.operation.application.port.BalanceReadCache;
import com.nfclick.operation.infrastructure.persistence.entity.ProcessedEventEntity;
import com.nfclick.operation.infrastructure.persistence.entity.BalanceReadEntity;
import com.nfclick.operation.infrastructure.persistence.springdata.BalanceReadJpaRepository;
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
    private static final Pattern TAG_UID = Pattern.compile("\"tagUid\":\"([^\"]+)\"");
    private static final Pattern BALANCE_AFTER = Pattern.compile("\"balanceAfter\":(-?[0-9]+)");
    private final ProcessedEventJpaRepository processedEvents;
    private final BalanceReadJpaRepository balanceReads;
    private final BalanceReadCache balanceReadCache;

    public OperationEventListener(ProcessedEventJpaRepository processedEvents,
                                  BalanceReadJpaRepository balanceReads,
                                  BalanceReadCache balanceReadCache) {
        this.processedEvents = processedEvents;
        this.balanceReads = balanceReads;
        this.balanceReadCache = balanceReadCache;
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

        String text = payload == null ? "" : payload;
        Matcher tagMatcher = TAG_UID.matcher(text);
        Matcher balanceMatcher = BALANCE_AFTER.matcher(text);
        if (tagMatcher.find() && balanceMatcher.find()) {
            String tagUid = tagMatcher.group(1);
            int balance = Integer.parseInt(balanceMatcher.group(1));
            balanceReads.findById(tagUid).ifPresentOrElse(
                    entity -> entity.update(balance, Instant.now()),
                    () -> balanceReads.save(new BalanceReadEntity(tagUid, balance, Instant.now())));
            balanceReadCache.invalidate(tagUid);
        }
    }
}
