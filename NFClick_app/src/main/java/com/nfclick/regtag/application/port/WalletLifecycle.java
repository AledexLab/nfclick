package com.nfclick.regtag.application.port;

public interface WalletLifecycle {
    void registerTag(String tagUid);

    void deleteTag(String tagUid);
}
