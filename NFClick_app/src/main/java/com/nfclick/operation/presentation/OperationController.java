package com.nfclick.operation.presentation;

import com.nfclick.operation.application.dto.OperationRequest;
import com.nfclick.operation.application.dto.OperationResponse;
import com.nfclick.operation.application.service.OperationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/operations")
public class OperationController {

    private final OperationService operationService;

    public OperationController(OperationService operationService) {
        this.operationService = operationService;
    }

    @PostMapping
    public ResponseEntity<OperationResponse> execute(@RequestBody OperationRequest request) {
        var operation = operationService.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(OperationResponse.from(operation));
    }

    @GetMapping
    public List<OperationResponse> list() {
        return operationService.getOperations().stream().map(OperationResponse::from).toList();
    }
}
