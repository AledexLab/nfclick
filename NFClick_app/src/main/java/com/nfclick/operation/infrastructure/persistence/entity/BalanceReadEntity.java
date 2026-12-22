package com.nfclick.operation.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "nfclick_balance_read")
public class BalanceReadEntity {
    @Id
    @Column(length = 128)
    private String tagUid;

    @Column(nullable = false)
    private int balance;

    @Column(nullable = false)
    private Instant updatedAt;

    protected BalanceReadEntity() {}

    public BalanceReadEntity(String tagUid, int balance, Instant updatedAt) {
        this.tagUid = tagUid;
        this.balance = balance;
        this.updatedAt = updatedAt;
    }

    public String getTagUid() { return tagUid; }
    public int getBalance() { return balance; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void update(int balance, Instant updatedAt) {
        this.balance = balance;
        this.updatedAt = updatedAt;
    }
}
