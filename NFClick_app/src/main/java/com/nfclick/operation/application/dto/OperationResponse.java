package com.nfclick.operation.application.dto;

import com.nfclick.operation.domain.model.Operation;

import java.time.LocalDateTime;

public record OperationResponse(
        Long operation_id,
        String tag_uid,
        int operation_count,
        String operation_type,
        int op_time_balance,
        LocalDateTime operation_date
) {
    public static OperationResponse from(Operation o) {
        return new OperationResponse(o.getOperationId(), o.getTagUid(), o.getOperationCount(),
                o.getOperationType().name(), o.getOpTimeBalance(), o.getOperationDate());
    }
}
