package com.nfclick.regtag.infrastructure.persistence.adapter;

import com.nfclick.regtag.domain.model.TagBalance;
import com.nfclick.regtag.domain.repository.TagBalanceRepository;
import com.nfclick.regtag.infrastructure.persistence.entity.TagBalanceEntity;
import com.nfclick.regtag.infrastructure.persistence.springdata.TagBalanceJPARepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TagBalanceRepositoryAdapter implements TagBalanceRepository {

    private final TagBalanceJPARepository repository;

    public TagBalanceRepositoryAdapter(TagBalanceJPARepository repository) {
        this.repository = repository;
    }

    private TagBalance toDomain(TagBalanceEntity e) {
        return TagBalance.restore(e.getTagBalanceId(), e.getTagUid(), e.getTagBalance(), e.getLastChangeDate());
    }

    @Override
    public TagBalance save(TagBalance b) {
        TagBalanceEntity entity;
        if (b.getTagBalanceId() == null) {
            entity = new TagBalanceEntity(b.getTagUid(), b.getTagBalance(), b.getLastChangeDate());
        } else {
            entity = repository.findById(b.getTagBalanceId()).orElseThrow();
            entity.update(b.getTagBalance(), b.getLastChangeDate());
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
