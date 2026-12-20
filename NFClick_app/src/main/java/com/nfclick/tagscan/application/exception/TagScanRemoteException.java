package com.nfclick.tagscan.application.exception;

public class TagScanRemoteException extends RuntimeException {

    private final int statusCode;
    private final String responseBody;

    public TagScanRemoteException(int statusCode, String message, String responseBody) {
        this(statusCode, message, responseBody, null);
    }

    public TagScanRemoteException(int statusCode, String message, String responseBody, Throwable cause) {
        super(message, cause);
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
