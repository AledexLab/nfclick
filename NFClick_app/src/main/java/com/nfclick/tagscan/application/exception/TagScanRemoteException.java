package com.nfclick.tagscan.application.exception;

public class TagScanRemoteException extends RuntimeException {

    private final int statusCode;
    private final String responseBody;

    public TagScanRemoteException(int statusCode, String message, String responseBody) {
        super(message);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getResponseBody() {
        return responseBody;
    }
}
