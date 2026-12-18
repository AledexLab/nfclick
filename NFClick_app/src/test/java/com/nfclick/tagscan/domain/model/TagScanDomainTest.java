package com.nfclick.tagscan.domain.model;

import com.nfclick.tagscan.domain.exception.InvalidTagScanException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TagScanDomainTest {

    @Test
    void createsValidScan() {
        TagScan scan = new TagScan("04A1B2", "device-1");

        assertNull(scan.getScanId());
        assertEquals("04A1B2", scan.getTagUid());
        assertEquals("device-1", scan.getDeviceId());
        assertNotNull(scan.getScanDate());
    }

    @Test
    void rejectsNullOrBlankTagUid() {
        assertThrows(InvalidTagScanException.class, () -> new TagScan(null, "device-1"));
        assertThrows(InvalidTagScanException.class, () -> new TagScan("  ", "device-1"));
    }

    @Test
    void rejectsNullOrBlankDeviceId() {
        assertThrows(InvalidTagScanException.class, () -> new TagScan("UID1", null));
        assertThrows(InvalidTagScanException.class, () -> new TagScan("UID1", ""));
    }

    @Test
    void restoreKeepsStoredValues() {
        LocalDateTime date = LocalDateTime.of(2026, 1, 1, 12, 0);
        TagScan scan = TagScan.restore(10L, "UID1", "device-1", date);

        assertEquals(10L, scan.getScanId());
        assertEquals("UID1", scan.getTagUid());
        assertEquals("device-1", scan.getDeviceId());
        assertEquals(date, scan.getScanDate());
    }
}
