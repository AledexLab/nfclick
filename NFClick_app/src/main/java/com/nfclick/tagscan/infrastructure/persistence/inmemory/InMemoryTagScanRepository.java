package com.nfclick.tagscan.infrastructure.persistence.inmemory;

import com.nfclick.tagscan.domain.model.TagScan;
import com.nfclick.tagscan.domain.repository.TagScanRepository;
import com.nfclick.tagscan.domain.exception.IdempotencyConflictException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@org.springframework.context.annotation.Profile("tagscan-service & inmemory")
@org.springframework.stereotype.Repository
public class InMemoryTagScanRepository implements TagScanRepository {

    private final List<TagScan> store = new CopyOnWriteArrayList<>();
    private final Map<String, TagScan> scansByIdempotencyKey = new HashMap<>();
    private final AtomicLong ids = new AtomicLong();

    @Override
    public synchronized TagScan saveScan(TagScan tagScan, String idempotencyKey) {
        TagScan existing = scansByIdempotencyKey.get(idempotencyKey);
        if (existing != null) {
            if (!existing.getTagUid().equals(tagScan.getTagUid())
                    || !existing.getDeviceId().equals(tagScan.getDeviceId())) {
                throw new IdempotencyConflictException();
            }
            return existing;
        }
        TagScan saved = TagScan.restore(ids.incrementAndGet(),
                tagScan.getTagUid(), tagScan.getDeviceId(), tagScan.getScanDate());
        store.add(saved);
        scansByIdempotencyKey.put(idempotencyKey, saved);
        return saved;
    }

    @Override
    public List<TagScan> getAllScans() {
        return new ArrayList<>(store);
    }
}
