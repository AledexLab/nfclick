package com.nfclick.regtag.presentation;

import com.nfclick.regtag.application.dto.TagBalanceResponse;
import com.nfclick.regtag.application.service.TagBalanceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/balances")
public class TagBalanceController {

    private final TagBalanceService tagBalanceService;

    public TagBalanceController(TagBalanceService tagBalanceService) {
        this.tagBalanceService = tagBalanceService;
    }

    @GetMapping
    public List<TagBalanceResponse> list() {
        return tagBalanceService.getBalances().stream().map(TagBalanceResponse::from).toList();
    }

    @GetMapping("/{tagUid}")
    public TagBalanceResponse get(@PathVariable String tagUid) {
        return TagBalanceResponse.from(tagBalanceService.getBalance(tagUid));
    }
}
