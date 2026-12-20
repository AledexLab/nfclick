package com.nfclick.tagscan.presentation;

import com.nfclick.tagscan.application.dto.TagScanResult;
import com.nfclick.tagscan.application.exception.TagScanRemoteException;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Profile("!tagscan-service")
public class TagScanClientExceptionHandler {

    @ExceptionHandler(TagScanRemoteException.class)
    public ResponseEntity<?> handleRemoteError(TagScanRemoteException exception) {
        if (exception.getResponseBody() != null && !exception.getResponseBody().isBlank()) {
            return ResponseEntity.status(exception.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(exception.getResponseBody());
        }
        return ResponseEntity.status(exception.getStatusCode())
                .body(new TagScanResult("ERROR", exception.getMessage(), null));
    }
}
