package com.nfclick.regtag.domain.exception;

public class DuplicateRegTagException extends RuntimeException {
    private final String tag_uid;

    public DuplicateRegTagException(String tag_uid) {
        super("Tag already registered!");
        this.tag_uid = tag_uid;
    }

    public String getTagUid() { return tag_uid; }
}
