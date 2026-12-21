package com.nfclick.operation.infrastructure.integration;

import com.nfclick.operation.application.service.TagBalanceService;
import com.nfclick.regtag.application.port.WalletLifecycle;
import org.springframework.stereotype.Component;

@Component
public class WalletLifecycleAdapter implements WalletLifecycle {

    private final TagBalanceService tagBalanceService;

    public WalletLifecycleAdapter(TagBalanceService tagBalanceService) {
        this.tagBalanceService = tagBalanceService;
    }

    @Override
    public void registerTag(String tagUid) {
        tagBalanceService.provisionForRegisteredTag(tagUid);
    }

    @Override
    public void deleteTag(String tagUid) {
        tagBalanceService.removeForDeletedTag(tagUid);
    }
}
