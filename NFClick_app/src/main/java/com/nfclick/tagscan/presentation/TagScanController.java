package com.nfclick.tagscan.presentation;

import com.nfclick.tagscan.application.dto.TagScanRequest;
import com.nfclick.tagscan.application.dto.TagScanResponse;
import com.nfclick.tagscan.application.service.TagScanGatewayService;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/api/scans")
@Profile("!tagscan-service")
public class TagScanController {

    private final TagScanGatewayService tagScanGatewayService;

    public TagScanController(TagScanGatewayService tagScanGatewayService) {
        this.tagScanGatewayService = tagScanGatewayService;
    }

    @PostMapping
    public ResponseEntity<String> scanTag(
            @RequestBody TagScanRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestAttribute("requestId") String requestId
    ) {
        tagScanGatewayService.registerScan(
                request,
                idempotencyKey == null || idempotencyKey.isBlank() ? requestId : idempotencyKey,
                requestId
        );
        return ResponseEntity.status(HttpStatus.CREATED).body("Card scan registered successfully!");
    }

    @GetMapping
    public List<TagScanResponse> getScanList(@RequestAttribute("requestId") String requestId) {
        return tagScanGatewayService.getAllScans(requestId);
    }
}
