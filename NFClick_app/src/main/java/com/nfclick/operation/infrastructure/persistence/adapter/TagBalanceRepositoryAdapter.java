package com.nfclick.operation.infrastructure.persistence.adapter;

import com.nfclick.operation.domain.model.TagBalance;
import com.nfclick.operation.domain.repository.TagBalanceRepository;
import com.nfclick.operation.infrastructure.persistence.entity.TagBalanceEntity;
import com.nfclick.operation.infrastructure.persistence.springdata.TagBalanceJPARepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TagBalanceRepositoryAdapter implements TagBalanceRepository {

    private final TagBalanceJPARepository repository;

    public TagBalanceRepositoryAdapter(TagBalanceJPARepository repository) {
        this.repository = repository;
    }

    private TagBalance toDomain(TagBalanceEntity entity) {
        return TagBalance.restore(entity.getTagBalanceId(), entity.getTagUid(),
                entity.getTagBalance(), entity.getLastChangeDate());
    }

    @Override
    public TagBalance save(TagBalance balance) {
        TagBalanceEntity entity;
        if (balance.getTagBalanceId() == null) {
            entity = new TagBalanceEntity(balance.getTagUid(), balance.getTagBalance(),
                    balance.getLastChangeDate());
        } else {
            entity = repository.findById(balance.getTagBalanceId()).orElseThrow();
            entity.update(balance.getTagBalance(), balance.getLastChangeDate());
        }
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<TagBalance> findByTagUidForUpdate(String tag_uid) {
        return repository.findByTagUidForUpdate(tag_uid).map(this::toDomain);
    }

    @Override
    public Optional<TagBalance> findByTagUid(String tag_uid) {
        return repository.findByTagUid(tag_uid).map(this::toDomain);
    }

    @Override
    public List<TagBalance> getAllBalances() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteByTagUid(String tag_uid) {
        repository.deleteByTagUid(tag_uid);
    }
}
