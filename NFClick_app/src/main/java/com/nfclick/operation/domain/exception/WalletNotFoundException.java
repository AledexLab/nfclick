package com.nfclick.operation.domain.exception;

public class WalletNotFoundException extends RuntimeException {
    private final String tagUid;

    public WalletNotFoundException(String tagUid) {
        super("Tag didn't found!");
        this.tagUid = tagUid;
    }

    public String getTagUid() {
        return tagUid;
    }
}
