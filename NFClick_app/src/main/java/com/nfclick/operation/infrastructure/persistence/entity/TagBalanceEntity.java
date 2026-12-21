package com.nfclick.operation.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tags_balance")
public class TagBalanceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long tag_balance_id;

    @Column(nullable = false, unique = true)
    private String tag_uid;

    @Column(nullable = false)
    private int tag_balance;

    @Column(nullable = false)
    private LocalDateTime last_change_date;

    public TagBalanceEntity(String tag_uid, int tag_balance, LocalDateTime last_change_date) {
        this.tag_uid = tag_uid;
        this.tag_balance = tag_balance;
        this.last_change_date = last_change_date;
    }

    protected TagBalanceEntity() {}

    public void update(int tag_balance, LocalDateTime last_change_date) {
        this.tag_balance = tag_balance;
        this.last_change_date = last_change_date;
    }

    public Long getTagBalanceId() { return tag_balance_id; }
    public String getTagUid() { return tag_uid; }
    public int getTagBalance() { return tag_balance; }
    public LocalDateTime getLastChangeDate() { return last_change_date; }
}
