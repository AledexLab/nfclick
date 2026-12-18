package com.nfclick.operation.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "operations_table")
public class OperationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long operation_id;

    @Column(nullable = false)
    private String tag_uid;

    @Column(nullable = false)
    private int operation_count;

    @Column(nullable = false)
    private String operation_type;

    @Column(nullable = false)
    private int op_time_balance;

    @Column(nullable = false)
    private LocalDateTime operation_date;

    public OperationEntity(String tag_uid, int operation_count, String operation_type,
                           int op_time_balance, LocalDateTime operation_date) {
        this.tag_uid = tag_uid;
        this.operation_count = operation_count;
        this.operation_type = operation_type;
        this.op_time_balance = op_time_balance;
        this.operation_date = operation_date;
    }

    protected OperationEntity() {}

    public Long getOperationId() { return operation_id; }
    public String getTagUid() { return tag_uid; }
    public int getOperationCount() { return operation_count; }
    public String getOperationType() { return operation_type; }
    public int getOpTimeBalance() { return op_time_balance; }
    public LocalDateTime getOperationDate() { return operation_date; }
}
