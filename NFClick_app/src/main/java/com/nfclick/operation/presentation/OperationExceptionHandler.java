package com.nfclick.operation.presentation;

import com.nfclick.operation.domain.exception.InsufficientBalanceException;
import com.nfclick.operation.domain.exception.InvalidOperationException;
import com.nfclick.operation.domain.exception.RegisteredTagNotFoundException;
import com.nfclick.operation.domain.exception.WalletNotFoundException;
import com.nfclick.shared.application.dto.ApiResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class OperationExceptionHandler {

    @ExceptionHandler(InvalidOperationException.class)
    public ResponseEntity<ApiResult> invalidOperation(InvalidOperationException exception) {
        return ResponseEntity.badRequest()
                .body(new ApiResult("ERROR", exception.getField() + ": " + exception.getMessage()));
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<ApiResult> insufficientBalance(InsufficientBalanceException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiResult("ERROR", exception.getMessage()));
    }

    @ExceptionHandler(WalletNotFoundException.class)
    public ResponseEntity<OperationErrorResponse> walletNotFound(WalletNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new OperationErrorResponse("ERROR", "tag_uid: " + exception.getMessage(),
                        exception.getTagUid()));
    }

    @ExceptionHandler(RegisteredTagNotFoundException.class)
    public ResponseEntity<OperationErrorResponse> tagNotFound(RegisteredTagNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new OperationErrorResponse("ERROR", "tag_uid: " + exception.getMessage(),
                        exception.getTagUid()));
    }

    public record OperationErrorResponse(String status, String message, String tag_uid) {}
}
