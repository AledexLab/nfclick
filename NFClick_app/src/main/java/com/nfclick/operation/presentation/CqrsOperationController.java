package com.nfclick.operation.presentation;

import com.nfclick.operation.application.dto.OperationRequest;
import com.nfclick.operation.application.service.OperationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/cqrs/operations")
public class CqrsOperationController {
    private final OperationService operationService;

    public CqrsOperationController(OperationService operationService) {
        this.operationService = operationService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> execute(@RequestBody OperationRequest request) {
        operationService.execute(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Map.of("status", "ACCEPTED", "tag_uid", request.tag_uid()));
    }
}
