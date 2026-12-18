package com.nfclick.regtag.domain.repository;

import com.nfclick.regtag.domain.model.TagBalance;

import java.util.List;
import java.util.Optional;

public interface TagBalanceRepository {

    TagBalance save(TagBalance balance);

    /** С блокировкой строки (SELECT ... FOR UPDATE) - вызывать внутри транзакции. */
    Optional<TagBalance> findByTagUidForUpdate(String tag_uid);

    Optional<TagBalance> findByTagUid(String tag_uid);

    List<TagBalance> getAllBalances();

    void deleteByTagUid(String tag_uid);
}
