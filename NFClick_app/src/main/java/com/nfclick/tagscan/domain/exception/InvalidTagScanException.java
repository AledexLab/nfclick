package com.nfclick.tagscan.domain.exception;

public class InvalidTagScanException extends RuntimeException {

    private final String field;

    public InvalidTagScanException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}