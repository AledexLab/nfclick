package com.nfclick.operation.domain.exception;

public class InvalidOperationException extends RuntimeException {
    private final String field;

    public InvalidOperationException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() { return field; }
}
