package com.nfclick.operation.application.service;

import com.nfclick.operation.domain.model.TagBalance;
import com.nfclick.operation.domain.exception.WalletNotFoundException;
import com.nfclick.operation.domain.repository.TagBalanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TagBalanceService {

    private final TagBalanceRepository tagBalanceRepository;

    public TagBalanceService(TagBalanceRepository tagBalanceRepository) {
        this.tagBalanceRepository = tagBalanceRepository;
    }

    @Transactional
    public void provisionForRegisteredTag(String tagUid) {
        tagBalanceRepository.findByTagUidForUpdate(tagUid)
                .orElseGet(() -> tagBalanceRepository.save(TagBalance.createNew(tagUid)));
    }

    @Transactional
    public void removeForDeletedTag(String tagUid) {
        tagBalanceRepository.deleteByTagUid(tagUid);
    }

    @Transactional(readOnly = true)
    public List<TagBalance> getBalances() {
        return tagBalanceRepository.getAllBalances();
    }

    @Transactional(readOnly = true)
    public TagBalance getBalance(String tagUid) {
        return tagBalanceRepository.findByTagUid(tagUid)
                .orElseThrow(() -> new WalletNotFoundException(tagUid));
    }
}
