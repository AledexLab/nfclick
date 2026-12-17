package com.nfclick.application.dto;

public record OperationRequest(
        String tag_uid,
        String operation_type,   // "ADD" | "SUBTRACT"
        Integer operation_count
) {}
