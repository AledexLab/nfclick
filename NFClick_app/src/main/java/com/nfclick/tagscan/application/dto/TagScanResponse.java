package com.nfclick.tagscan.application.dto;

import com.nfclick.tagscan.domain.model.TagScan;

import java.time.LocalDateTime;

public record TagScanResponse (
    Long scan_id,
    String tag_uid,
    String device_id,
    LocalDateTime scan_date
){
    public static TagScanResponse from (TagScan s) {
        return new TagScanResponse(s.getScanId(), s.getTagUid(), s.getDeviceId(), s.getScanDate());
    }
}
