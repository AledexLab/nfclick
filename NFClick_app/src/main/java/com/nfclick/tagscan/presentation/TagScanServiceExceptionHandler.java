package com.nfclick.tagscan.presentation;

import com.nfclick.tagscan.application.dto.TagScanResult;
import com.nfclick.tagscan.domain.exception.IdempotencyConflictException;
import com.nfclick.tagscan.domain.exception.InvalidTagScanException;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Profile("tagscan-service")
public class TagScanServiceExceptionHandler {

    @ExceptionHandler(InvalidTagScanException.class)
    public ResponseEntity<TagScanResult> invalidScan(InvalidTagScanException exception) {
        return ResponseEntity.badRequest()
                .body(new TagScanResult("ERROR", exception.getField() + ": " + exception.getMessage(), null));
    }

    @ExceptionHandler(IdempotencyConflictException.class)
    public ResponseEntity<TagScanResult> idempotencyConflict(IdempotencyConflictException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new TagScanResult("ERROR", exception.getMessage(), null));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<TagScanResult> malformedRequest(HttpMessageNotReadableException exception) {
        return ResponseEntity.badRequest()
                .body(new TagScanResult("ERROR", "Malformed JSON request body.", null));
    }
}
