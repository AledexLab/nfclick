package com.nfclick.operation.domain.exception;

public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(String tag_uid, int balance, int requested) {
        super("Insufficient balance for tag " + tag_uid + ": balance " + balance + ", requested " + requested);
    }
}
