package com.nfclick.presentation;

import com.nfclick.application.dto.ApiResult;
import com.nfclick.application.dto.RegTagResult;
import com.nfclick.application.dto.TagScanResult;
import com.nfclick.domain.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(InvalidTagScanException.class)
    public ResponseEntity<TagScanResult> invalidScan(InvalidTagScanException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new TagScanResult("ERROR", e.getField() + ": " + e.getMessage(), null));
    }

    @ExceptionHandler(InvalidRegTagException.class)
    public ResponseEntity<RegTagResult> invalidRegTag(InvalidRegTagException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new RegTagResult("ERROR", e.getField() + ": " + e.getMessage(), null));
    }

    @ExceptionHandler(RegTagNotFoundException.class)
    public ResponseEntity<RegTagResult> notFoundRegTag(RegTagNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new RegTagResult("ERROR", e.getField() + ": " + e.getMessage(), e.getTagUid()));
    }

    @ExceptionHandler(DuplicateRegTagException.class)
    public ResponseEntity<RegTagResult> duplicateRegTag(DuplicateRegTagException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new RegTagResult("ERROR", "tag_uid: " + e.getMessage(), e.getTagUid()));
    }

    @ExceptionHandler(InvalidOperationException.class)
    public ResponseEntity<ApiResult> invalidOperation(InvalidOperationException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiResult("ERROR", e.getField() + ": " + e.getMessage()));
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<ApiResult> insufficientBalance(InsufficientBalanceException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiResult("ERROR", e.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResult> badJson(HttpMessageNotReadableException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiResult("ERROR", "Malformed JSON request body!"));
    }
}
