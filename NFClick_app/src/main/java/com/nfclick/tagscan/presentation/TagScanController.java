package com.nfclick.tagscan.presentation;

import com.nfclick.tagscan.application.dto.TagScanRequest;
import com.nfclick.tagscan.application.dto.TagScanResponse;
import com.nfclick.tagscan.application.service.TagScanService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/api/scans")
public class TagScanController {

    private final TagScanService tagScanService;

    public TagScanController(TagScanService tagScanService) {
        this.tagScanService = tagScanService;
    }

    @PostMapping
    public ResponseEntity<String> scanTag(
            @RequestBody TagScanRequest request
    ) {
        tagScanService.registerScan(request);

        return ResponseEntity.status(HttpStatus.CREATED).body("Card scan registered successfully!");
    }

    @GetMapping
    public List<TagScanResponse> getScanList() {
        return tagScanService.getScansList()
                .stream()
                .map(TagScanResponse::from)
                .toList();
    }
}
