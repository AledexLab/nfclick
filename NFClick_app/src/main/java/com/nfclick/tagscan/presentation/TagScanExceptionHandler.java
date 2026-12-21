package com.nfclick.tagscan.presentation;

import com.nfclick.tagscan.application.dto.TagScanResult;
import com.nfclick.tagscan.domain.exception.InvalidTagScanException;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Profile("!tagscan-service")
public class TagScanExceptionHandler {

    @ExceptionHandler(InvalidTagScanException.class)
    public ResponseEntity<TagScanResult> invalidScan(InvalidTagScanException exception) {
        return ResponseEntity.badRequest().body(new TagScanResult("ERROR",
                exception.getField() + ": " + exception.getMessage(), null));
    }
}
