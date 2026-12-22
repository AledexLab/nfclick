package com.nfclick.operation.application.service;

import com.nfclick.operation.application.port.BalanceReadQuery;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CqrsBalanceQueryService {
    private final BalanceReadQuery balanceReads;

    public CqrsBalanceQueryService(BalanceReadQuery balanceReads) {
        this.balanceReads = balanceReads;
    }

    public Optional<BalanceReadQuery.ReadBalance> findByTagUid(String tagUid) {
        return balanceReads.findByTagUid(tagUid);
    }
}
