package com.nfclick.tagscan.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

///field access - hibernate берет и вносит данные напрямую из полей даже если private
/// property access - hibernate использует геттеры и сеттеры
/// зависит от того где стоит аннотация (@Id) - над полем или над геттером

@Entity
@Table(name = "scans_table")
public class TagScanEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long scan_id;

    private String tag_uid;

    private String device_id;

    private LocalDateTime scan_date;

    @Column(name = "idempotency_key", unique = true, length = 128)
    private String idempotencyKey;

    public TagScanEntity(
            String tag_uid,
            String device_id,
            LocalDateTime scan_date,
            String idempotencyKey
    ) {
        this.tag_uid = tag_uid;
        this.device_id = device_id;
        this.scan_date = scan_date;
        this.idempotencyKey = idempotencyKey;
    }

    protected TagScanEntity() {}

    public Long getScanId() {return scan_id;};
    public String getTagUid() {return tag_uid;};
    public String getDeviceId() {return device_id;};
    public LocalDateTime getScanDate() {return scan_date;};
    public String getIdempotencyKey() {return idempotencyKey;}

}
