package com.nfclick.regtag.presentation;

import com.nfclick.regtag.application.dto.RegTagRequest;
import com.nfclick.regtag.application.dto.RegTagResponse;
import com.nfclick.regtag.application.dto.RegTagResult;
import com.nfclick.regtag.application.service.RegTagService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reg-tags")
public class RegTagController {

    private final RegTagService regTagService;

    public RegTagController(RegTagService regTagService) {
        this.regTagService = regTagService;
    }

    @PostMapping
    public ResponseEntity<RegTagResult> register(@RequestBody RegTagRequest request) {
        var saved = regTagService.saveRegTag(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new RegTagResult("OK", "Tag registered successfully!", saved.getTagUid()));
    }

    @DeleteMapping("/{tagUid}")
    public ResponseEntity<RegTagResult> delete(@PathVariable String tagUid) {
        regTagService.deleteRegTag(tagUid);
        return ResponseEntity.ok(new RegTagResult("OK", "Tag deleted successfully!", tagUid));
    }

    @GetMapping
    public List<RegTagResponse> list() {
        return regTagService.getRegTags().stream().map(RegTagResponse::from).toList();
    }
}
