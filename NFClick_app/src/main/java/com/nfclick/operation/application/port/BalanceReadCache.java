package com.nfclick.operation.application.port;

import java.util.Optional;
import java.util.function.Supplier;

public interface BalanceReadCache {
    Optional<BalanceReadQuery.ReadBalance> getOrLoad(
            String tagUid, Supplier<Optional<BalanceReadQuery.ReadBalance>> loader);

    void invalidate(String tagUid);
}
