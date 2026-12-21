package com.nfclick.operation.domain.exception;

public class RegisteredTagNotFoundException extends RuntimeException {
    private final String tagUid;

    public RegisteredTagNotFoundException(String tagUid) {
        super("Tag didn't found!");
        this.tagUid = tagUid;
    }

    public String getTagUid() {
        return tagUid;
    }
}
