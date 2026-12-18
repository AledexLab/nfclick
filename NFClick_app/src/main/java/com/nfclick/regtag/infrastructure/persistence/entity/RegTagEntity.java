package com.nfclick.regtag.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reg_tags_table")
public class RegTagEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reg_tag_id;

    @Column(nullable = false, unique = true)
    private String tag_uid;

    private String user_email;

    private String user_phone;

    private LocalDateTime registration_date;

    public RegTagEntity(
            String tag_uid,
            String user_email,
            String user_phone,
            LocalDateTime registration_date
    ) {
        this.tag_uid = tag_uid;
        this.user_email = user_email;
        this.user_phone = user_phone;
        this.registration_date = registration_date;
    }

    protected RegTagEntity() {}

    public Long getRegTagId() {
        return reg_tag_id;
    }

    public String getTagUid() {
        return tag_uid;
    }

    public String getUserEmail() {
        return user_email;
    }

    public String getUserPhone() {
        return user_phone;
    }

    public LocalDateTime getRegistrationDate() {
        return registration_date;
    }

}
