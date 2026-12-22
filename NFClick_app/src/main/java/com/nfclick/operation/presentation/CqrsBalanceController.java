package com.nfclick.operation.presentation;

import com.nfclick.operation.application.service.CqrsBalanceQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/cqrs/balances")
public class CqrsBalanceController {
    private final CqrsBalanceQueryService balanceQueries;

    public CqrsBalanceController(CqrsBalanceQueryService balanceQueries) {
        this.balanceQueries = balanceQueries;
    }

    @GetMapping("/{tagUid}")
    public ResponseEntity<Map<String, Object>> get(@PathVariable String tagUid) {
        var found = balanceQueries.findByTagUid(tagUid);
        if (found.isPresent()) {
            var read = found.get();
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("tag_uid", read.tagUid());
            body.put("balance", read.balance());
            body.put("updated_at", read.updatedAt().toString());
            body.put("source", "read_model");
            return ResponseEntity.ok(body);
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("tag_uid", tagUid);
        body.put("status", "PENDING_PROJECTION");
        return ResponseEntity.ok(body);
    }
}
