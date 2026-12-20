package com.nfclick.tagscan.infrastructure.persistence.springdata;

import com.nfclick.tagscan.infrastructure.persistence.entity.TagScanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface TagScanJPARepository
        extends JpaRepository<TagScanEntity, Long> {

    @Modifying
    @Query(value = """
            INSERT INTO scans_table (tag_uid, device_id, scan_date, idempotency_key)
            VALUES (:tagUid, :deviceId, :scanDate, :idempotencyKey)
            ON CONFLICT (idempotency_key) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("tagUid") String tagUid,
            @Param("deviceId") String deviceId,
            @Param("scanDate") LocalDateTime scanDate,
            @Param("idempotencyKey") String idempotencyKey
    );

    Optional<TagScanEntity> findByIdempotencyKey(String idempotencyKey);
}
