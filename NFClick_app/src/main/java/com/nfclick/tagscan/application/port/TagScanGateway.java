package com.nfclick.tagscan.application.port;

import com.nfclick.tagscan.domain.model.TagScan;

import java.util.List;

public interface TagScanGateway {

    void registerScan(TagScan scan, String idempotencyKey, String requestId);

    List<TagScan> getAllScans(String requestId);
}
