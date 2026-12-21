package com.nfclick.operation.domain.model;

import com.nfclick.operation.domain.exception.InsufficientBalanceException;
import com.nfclick.operation.domain.exception.InvalidOperationException;

import java.time.LocalDateTime;

public class TagBalance {

    private final Long tag_balance_id;
    private final String tag_uid;
    private int tag_balance;
    private LocalDateTime last_change_date;

    private TagBalance(Long id, String tag_uid, int balance, LocalDateTime last_change_date) {
        if (tag_uid == null || tag_uid.isBlank()) {
            throw new InvalidOperationException("tag_uid", "Tag UID is empty!");
        }
        this.tag_balance_id = id;
        this.tag_uid = tag_uid;
        this.tag_balance = balance;
        this.last_change_date = last_change_date;
    }

    public static TagBalance createNew(String tag_uid) {
        return new TagBalance(null, tag_uid, 0, LocalDateTime.now());
    }

    public static TagBalance restore(Long id, String tag_uid, int balance, LocalDateTime date) {
        if (balance < 0) {
            throw new InvalidOperationException("tag_balance", "Balance cannot be negative!");
        }
        return new TagBalance(id, tag_uid, balance, date);
    }

    public Operation apply(OperationType type, int count) {
        if (type == null) {
            throw new InvalidOperationException("operation_type", "Operation type is empty!");
        }
        if (count <= 0) {
            throw new InvalidOperationException("operation_count", "Count must be greater than zero!");
        }

        int newBalance;
        try {
            newBalance = switch (type) {
                case ADD -> Math.addExact(tag_balance, count);
                case SUBTRACT -> {
                    if (tag_balance < count) {
                        throw new InsufficientBalanceException(tag_uid, tag_balance, count);
                    }
                    yield tag_balance - count;
                }
            };
        } catch (ArithmeticException e) {
            throw new InvalidOperationException("operation_count", "Balance overflow!");
        }

        this.tag_balance = newBalance;
        this.last_change_date = LocalDateTime.now();
        return Operation.create(tag_uid, type, count, newBalance);
    }

    public Long getTagBalanceId() { return tag_balance_id; }
    public String getTagUid() { return tag_uid; }
    public int getTagBalance() { return tag_balance; }
    public LocalDateTime getLastChangeDate() { return last_change_date; }
}
