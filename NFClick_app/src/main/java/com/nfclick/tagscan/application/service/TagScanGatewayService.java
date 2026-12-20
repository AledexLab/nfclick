package com.nfclick.tagscan.application.service;

import com.nfclick.tagscan.application.dto.TagScanRequest;
import com.nfclick.tagscan.application.dto.TagScanResponse;
import com.nfclick.tagscan.application.port.TagScanGateway;
import com.nfclick.tagscan.domain.model.TagScan;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Profile("!tagscan-service")
public class TagScanGatewayService {

    private final TagScanGateway tagScanGateway;

    public TagScanGatewayService(TagScanGateway tagScanGateway) {
        this.tagScanGateway = tagScanGateway;
    }

    public void registerScan(TagScanRequest request, String idempotencyKey, String requestId) {
        tagScanGateway.registerScan(
                new TagScan(request.tag_uid(), request.device_id()),
                idempotencyKey,
                requestId
        );
    }

    public List<TagScanResponse> getAllScans(String requestId) {
        return tagScanGateway.getAllScans(requestId).stream()
                .map(TagScanResponse::from)
                .toList();
    }
}
