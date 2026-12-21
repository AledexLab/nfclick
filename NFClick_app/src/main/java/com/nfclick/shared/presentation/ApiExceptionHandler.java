package com.nfclick.shared.presentation;

import com.nfclick.shared.application.dto.ApiResult;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResult> badJson(HttpMessageNotReadableException exception) {
        return ResponseEntity.badRequest()
                .body(new ApiResult("ERROR", "Malformed JSON request body!"));
    }
}
