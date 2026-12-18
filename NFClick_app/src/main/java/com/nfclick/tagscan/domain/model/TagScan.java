package com.nfclick.tagscan.domain.model;

import com.nfclick.tagscan.domain.exception.InvalidTagScanException;

import java.time.LocalDateTime;
public class TagScan {

    private final Long scan_id;
    private final String tag_uid;
    private final String device_id;
    private final LocalDateTime scan_date;

    public TagScan(String tag_uid, String device_id) {
        if (tag_uid == null || tag_uid.isBlank()) {
            throw new InvalidTagScanException("tag_uid", "Tag id mustn't be empty!");
        }
        if (device_id == null || device_id.isBlank()) {
            throw new InvalidTagScanException("device_id", "Device name id mustn't be empty!");
        }

        this.scan_id = null;
        this.tag_uid = tag_uid;
        this.device_id = device_id;
        this.scan_date = LocalDateTime.now();
    }

    private TagScan(Long scan_id, String tag_uid, String device_id, LocalDateTime scan_date) {
        this.scan_id = scan_id;
        this.tag_uid = tag_uid;
        this.device_id = device_id;
        this.scan_date = scan_date;
    }

    public static TagScan restore(Long re_scan_id, String re_tag_uid, String re_device_id, LocalDateTime re_scan_date) {
        return new TagScan(re_scan_id, re_tag_uid, re_device_id, re_scan_date);
    }

    public Long getScanId() {return scan_id; }

    public String getTagUid() {
        return tag_uid;
    }

    public String getDeviceId() {
        return device_id;
    }

    public LocalDateTime getScanDate() {
        return scan_date;
    }
}
