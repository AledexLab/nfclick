package com.nfclick.tagscan.application.service;

import com.nfclick.tagscan.application.dto.TagScanRequest;
import com.nfclick.tagscan.domain.exception.IdempotencyConflictException;
import com.nfclick.tagscan.infrastructure.persistence.inmemory.InMemoryTagScanRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TagScanServiceTest {

    @Test
    void replayWithSameKeyAndPayloadReturnsTheOriginalScan() {
        TagScanService service = new TagScanService(new InMemoryTagScanRepository());
        TagScanRequest request = new TagScanRequest("tag-1", "reader-1");

        var first = service.registerScan(request, "request-123");
        var replay = service.registerScan(request, "request-123");

        assertEquals(first.getScanId(), replay.getScanId());
        assertEquals(1, service.getScansList().size());
    }

    @Test
    void reusingKeyWithDifferentPayloadIsRejected() {
        TagScanService service = new TagScanService(new InMemoryTagScanRepository());
        service.registerScan(new TagScanRequest("tag-1", "reader-1"), "request-123");

        assertThrows(
                IdempotencyConflictException.class,
                () -> service.registerScan(new TagScanRequest("tag-2", "reader-1"), "request-123")
        );
        assertEquals(1, service.getScansList().size());
    }
}
