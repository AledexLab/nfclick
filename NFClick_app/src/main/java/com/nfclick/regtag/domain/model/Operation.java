package com.nfclick.regtag.domain.model;

import java.time.LocalDateTime;

public class Operation {

    private final Long operation_id;
    private final String tag_uid;
    private final int operation_count;
    private final OperationType operation_type;
    private final int op_time_balance;
    private final LocalDateTime operation_date;

    private Operation(Long operation_id, String tag_uid, int operation_count,
                      OperationType operation_type, int op_time_balance, LocalDateTime operation_date) {
        this.operation_id = operation_id;
        this.tag_uid = tag_uid;
        this.operation_count = operation_count;
        this.operation_type = operation_type;
        this.op_time_balance = op_time_balance;
        this.operation_date = operation_date;
    }

    public static Operation create(String tag_uid, OperationType type, int count, int balanceAfter) {
        return new Operation(null, tag_uid, count, type, balanceAfter, LocalDateTime.now());
    }

    public static Operation restore(Long id, String tag_uid, int count, OperationType type,
                                    int balanceAfter, LocalDateTime date) {
        return new Operation(id, tag_uid, count, type, balanceAfter, date);
    }

    public Long getOperationId() { return operation_id; }
    public String getTagUid() { return tag_uid; }
    public int getOperationCount() { return operation_count; }
    public OperationType getOperationType() { return operation_type; }
    public int getOpTimeBalance() { return op_time_balance; }
    public LocalDateTime getOperationDate() { return operation_date; }
}
