package com.nfclick.tagscan.application.service;

import com.nfclick.tagscan.domain.model.TagScan;
import com.nfclick.tagscan.domain.repository.TagScanRepository;
import com.nfclick.tagscan.application.dto.TagScanRequest;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Profile("tagscan-service")
public class TagScanService {

    private final TagScanRepository tagScanRepository;

    public TagScanService(TagScanRepository repository) {
        this.tagScanRepository = repository;
    }

    @Transactional
    public TagScan registerScan(TagScanRequest request, String idempotencyKey) {
        TagScan tagScan = new TagScan(
                request.tag_uid(),
                request.device_id()
        );
        return tagScanRepository.saveScan(tagScan, idempotencyKey);
    }

    public List<TagScan> getScansList() {
        return tagScanRepository.getAllScans();
    }
}
