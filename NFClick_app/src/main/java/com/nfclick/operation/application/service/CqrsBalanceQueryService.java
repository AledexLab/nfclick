package com.nfclick.operation.application.service;

import com.nfclick.operation.application.port.BalanceReadCache;
import com.nfclick.operation.application.port.BalanceReadQuery;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CqrsBalanceQueryService {
    private final BalanceReadQuery balanceReads;
    private final BalanceReadCache cache;

    public CqrsBalanceQueryService(BalanceReadQuery balanceReads, BalanceReadCache cache) {
        this.balanceReads = balanceReads;
        this.cache = cache;
    }

    public Optional<BalanceReadQuery.ReadBalance> findByTagUid(String tagUid) {
        return cache.getOrLoad(tagUid, () -> balanceReads.findByTagUid(tagUid));
    }
}
