package com.nfclick.tagscan.infrastructure.persistence.adapter;

import com.nfclick.tagscan.domain.model.TagScan;
import com.nfclick.tagscan.domain.repository.TagScanRepository;
import com.nfclick.tagscan.infrastructure.persistence.entity.TagScanEntity;
import com.nfclick.tagscan.infrastructure.persistence.springdata.TagScanJPARepository;
import com.nfclick.tagscan.domain.exception.IdempotencyConflictException;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Profile("tagscan-service & !inmemory")
public class TagScanRepositoryAdapter implements TagScanRepository {

    private final TagScanJPARepository repository;

    public TagScanRepositoryAdapter(
            TagScanJPARepository repository
    ) {
        this.repository = repository;
    }

    private TagScan toDomain(TagScanEntity e) {
        return TagScan.restore(e.getScanId(), e.getTagUid(), e.getDeviceId(), e.getScanDate());
    }

    @Override
    @Transactional
    public TagScan saveScan(TagScan tagScan, String idempotencyKey) {
        repository.insertIfAbsent(
                tagScan.getTagUid(),
                tagScan.getDeviceId(),
                tagScan.getScanDate(),
                idempotencyKey
        );
        TagScanEntity saved = repository.findByIdempotencyKey(idempotencyKey)
                .orElseThrow(() -> new IllegalStateException("Persisted scan was not found after insert."));
        if (!saved.getTagUid().equals(tagScan.getTagUid())
                || !saved.getDeviceId().equals(tagScan.getDeviceId())) {
            throw new IdempotencyConflictException();
        }
        return toDomain(saved);
    }

    @Override
    public List<TagScan> getAllScans() {
        List<TagScanEntity> bdScans = repository.findAll();
        return bdScans.stream().map(el ->
                TagScan.restore(el.getScanId(), el.getTagUid(), el.getDeviceId(), el.getScanDate())
        ).toList();
    }
}
