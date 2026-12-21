package com.nfclick.operation.domain.repository;

import com.nfclick.operation.domain.model.TagBalance;

import java.util.List;
import java.util.Optional;

public interface TagBalanceRepository {

    TagBalance save(TagBalance balance);

    Optional<TagBalance> findByTagUidForUpdate(String tag_uid);

    Optional<TagBalance> findByTagUid(String tag_uid);

    List<TagBalance> getAllBalances();

    void deleteByTagUid(String tag_uid);
}
