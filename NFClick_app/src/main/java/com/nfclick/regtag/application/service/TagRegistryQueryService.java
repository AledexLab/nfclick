package com.nfclick.regtag.application.service;

import com.nfclick.regtag.domain.repository.RegTagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TagRegistryQueryService {

    private final RegTagRepository regTagRepository;

    public TagRegistryQueryService(RegTagRepository regTagRepository) {
        this.regTagRepository = regTagRepository;
    }

    @Transactional(readOnly = true)
    public boolean isRegistered(String tagUid) {
        return regTagRepository.existsByTagUid(tagUid);
    }
}
