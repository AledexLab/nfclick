package com.nfclick.tagscan.presentation;

import com.nfclick.tagscan.application.dto.TagScanRequest;
import com.nfclick.tagscan.application.dto.TagScanResponse;
import com.nfclick.tagscan.application.service.TagScanService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/scans")
@Profile("tagscan-service")
public class TagScanServiceController {

    private final TagScanService tagScanService;

    public TagScanServiceController(TagScanService tagScanService) {
        this.tagScanService = tagScanService;
    }

    @PostMapping
    public ResponseEntity<String> registerScan(
            @RequestBody TagScanRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestAttribute("requestId") String requestId
    ) {
        String effectiveKey = idempotencyKey == null || idempotencyKey.isBlank()
                ? requestId
                : idempotencyKey;
        if (effectiveKey.length() > 128) {
            throw new com.nfclick.tagscan.domain.exception.InvalidTagScanException(
                    "Idempotency-Key",
                    "must not exceed 128 characters."
            );
        }
        tagScanService.registerScan(request, effectiveKey);
        return ResponseEntity.status(HttpStatus.CREATED).body("Card scan registered successfully!");
    }

    @GetMapping
    public List<TagScanResponse> getScans() {
        return tagScanService.getScansList()
                .stream()
                .map(TagScanResponse::from)
                .toList();
    }
}
