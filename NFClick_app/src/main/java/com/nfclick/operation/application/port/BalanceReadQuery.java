package com.nfclick.operation.application.port;

import java.time.Instant;
import java.util.Optional;

public interface BalanceReadQuery {
    Optional<ReadBalance> findByTagUid(String tagUid);

    record ReadBalance(String tagUid, int balance, Instant updatedAt) {}
}
