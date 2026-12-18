package com.nfclick.regtag.domain.repository;

import com.nfclick.regtag.domain.model.RegTag;

import java.util.List;

public interface RegTagRepository {

    RegTag registerTag(RegTag regTag);

    Long deleteByTagUid(String tag_uid);

    boolean existsByTagUid(String tag_uid);

    List<RegTag> getAllRegTags();
}
