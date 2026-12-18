package com.nfclick.regtag.domain.exception;

public class RegTagNotFoundException extends RuntimeException {
    private final String tag_uid;
    private final String field;

    public RegTagNotFoundException(String field, String message, String tag_uid) {
        super(message);

        this.tag_uid = tag_uid;
        this.field = field;
    }

    public String getTagUid() {
        return tag_uid;
    }

    public String getField() {
        return field;
    }
}
