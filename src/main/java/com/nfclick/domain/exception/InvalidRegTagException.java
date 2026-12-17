package com.nfclick.domain.exception;

public class InvalidRegTagException extends RuntimeException {

    private final String field;

    public InvalidRegTagException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}