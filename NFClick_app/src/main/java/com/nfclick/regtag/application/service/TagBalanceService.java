package com.nfclick.regtag.application.service;

import com.nfclick.regtag.domain.exception.RegTagNotFoundException;
import com.nfclick.regtag.domain.model.TagBalance;
import com.nfclick.regtag.domain.repository.TagBalanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TagBalanceService {

    private final TagBalanceRepository tagBalanceRepository;

    public TagBalanceService(TagBalanceRepository tagBalanceRepository) {
        this.tagBalanceRepository = tagBalanceRepository;
    }

    @Transactional(readOnly = true)
    public List<TagBalance> getBalances() {
        return tagBalanceRepository.getAllBalances();
    }

    @Transactional(readOnly = true)
    public TagBalance getBalance(String tag_uid) {
        return tagBalanceRepository.findByTagUid(tag_uid)
                .orElseThrow(() -> new RegTagNotFoundException("tag_uid", "Tag didn't found!", tag_uid));
    }
}
