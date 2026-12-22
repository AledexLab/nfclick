package com.nfclick.operation.application.port;

import java.time.Instant;

public interface OperationOutbox {
    void save(String eventId, String eventType, String payload, Instant createdAt);
}
