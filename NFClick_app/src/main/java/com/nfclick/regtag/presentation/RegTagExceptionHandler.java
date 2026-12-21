package com.nfclick.regtag.presentation;

import com.nfclick.regtag.application.dto.RegTagResult;
import com.nfclick.regtag.domain.exception.DuplicateRegTagException;
import com.nfclick.regtag.domain.exception.InvalidRegTagException;
import com.nfclick.regtag.domain.exception.RegTagNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RegTagExceptionHandler {

    @ExceptionHandler(InvalidRegTagException.class)
    public ResponseEntity<RegTagResult> invalidRegTag(InvalidRegTagException exception) {
        return ResponseEntity.badRequest().body(new RegTagResult("ERROR",
                exception.getField() + ": " + exception.getMessage(), null));
    }

    @ExceptionHandler(RegTagNotFoundException.class)
    public ResponseEntity<RegTagResult> notFoundRegTag(RegTagNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new RegTagResult("ERROR",
                exception.getField() + ": " + exception.getMessage(), exception.getTagUid()));
    }

    @ExceptionHandler(DuplicateRegTagException.class)
    public ResponseEntity<RegTagResult> duplicateRegTag(DuplicateRegTagException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new RegTagResult("ERROR",
                "tag_uid: " + exception.getMessage(), exception.getTagUid()));
    }
}
