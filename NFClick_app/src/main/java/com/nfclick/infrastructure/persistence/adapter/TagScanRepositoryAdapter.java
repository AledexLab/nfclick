package com.nfclick.infrastructure.persistence.adapter;

import com.nfclick.domain.model.TagScan;
import com.nfclick.domain.repository.TagScanRepository;
import com.nfclick.infrastructure.persistence.entity.TagScanEntity;
import com.nfclick.infrastructure.persistence.springdata.TagScanJPARepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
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
    public TagScan saveScan(TagScan tagScan) {
        TagScanEntity entity = new TagScanEntity(
                tagScan.getTagUid(),
                tagScan.getDeviceId(),
                tagScan.getScanDate()
        );

        TagScanEntity saved = repository.save(entity);   // здесь появляется scan_id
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
