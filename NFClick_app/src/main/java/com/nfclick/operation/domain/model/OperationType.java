package com.nfclick.operation.domain.model;

import com.nfclick.operation.domain.exception.InvalidOperationException;

public enum OperationType {
    ADD,
    SUBTRACT;

    public static OperationType parse(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidOperationException("operation_type", "Operation type is empty!");
        }
        try {
            return OperationType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidOperationException("operation_type", "Unknown operation type! Use ADD or SUBTRACT.");
        }
    }
}
