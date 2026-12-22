package com.nfclick.operation.infrastructure.persistence.adapter;

import com.nfclick.operation.application.port.BalanceReadCache;
import com.nfclick.operation.application.port.BalanceReadQuery;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Component
public class BalanceReadCacheAdapter implements BalanceReadCache {
    private static final long TTL_SECONDS = 5;
    private static final int MAX_ENTRIES = 10_000;

    private final Map<String, Entry> entries = new ConcurrentHashMap<>();

    @Override
    public Optional<BalanceReadQuery.ReadBalance> getOrLoad(
            String tagUid, Supplier<Optional<BalanceReadQuery.ReadBalance>> loader) {
        Instant now = Instant.now();
        Entry entry = entries.get(tagUid);
        if (entry != null && entry.expiresAt.isAfter(now)) {
            return entry.value;
        }
        synchronized (tagUid.intern()) {
            entry = entries.get(tagUid);
            now = Instant.now();
            if (entry != null && entry.expiresAt.isAfter(now)) {
                return entry.value;
            }
            Optional<BalanceReadQuery.ReadBalance> value = loader.get();
            if (entries.size() >= MAX_ENTRIES) {
                entries.entrySet().stream().min(Map.Entry.comparingByValue(
                        (a, b) -> a.expiresAt.compareTo(b.expiresAt))).ifPresent(e -> entries.remove(e.getKey()));
            }
            entries.put(tagUid, new Entry(value, now.plusSeconds(TTL_SECONDS)));
            return value;
        }
    }

    @Override
    public void invalidate(String tagUid) {
        entries.remove(tagUid);
    }

    private record Entry(Optional<BalanceReadQuery.ReadBalance> value, Instant expiresAt) {}
}
