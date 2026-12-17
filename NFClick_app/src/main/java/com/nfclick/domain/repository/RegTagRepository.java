package com.nfclick.domain.repository;

import com.nfclick.domain.model.RegTag;

import java.util.List;

public interface RegTagRepository {

    RegTag registerTag(RegTag regTag);

    Long deleteByTagUid(String tag_uid);

    boolean existsByTagUid(String tag_uid);

    List<RegTag> getAllRegTags();
}
