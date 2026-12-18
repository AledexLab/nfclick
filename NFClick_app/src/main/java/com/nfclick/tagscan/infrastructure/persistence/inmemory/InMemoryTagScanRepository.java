package com.nfclick.tagscan.infrastructure.persistence.inmemory;

import com.nfclick.tagscan.domain.model.TagScan;
import com.nfclick.tagscan.domain.repository.TagScanRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

// Эксперимент 1: замена хранилища. Включается профилем: --spring.profiles.active=inmemory
// Адаптер для JPA нужно пометить @Profile("!inmemory").
@org.springframework.context.annotation.Profile("inmemory")
@org.springframework.stereotype.Repository
public class InMemoryTagScanRepository implements TagScanRepository {

    private final List<TagScan> store = new CopyOnWriteArrayList<>();
    private final AtomicLong ids = new AtomicLong();

    @Override
    public TagScan saveScan(TagScan tagScan) {
        TagScan saved = TagScan.restore(ids.incrementAndGet(),
                tagScan.getTagUid(), tagScan.getDeviceId(), tagScan.getScanDate());
        store.add(saved);
        return saved;
    }

    @Override
    public List<TagScan> getAllScans() {
        return new ArrayList<>(store);
    }
}
