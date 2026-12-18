package com.nfclick.regtag.infrastructure.persistence.adapter;

import com.nfclick.regtag.domain.exception.DuplicateRegTagException;
import com.nfclick.regtag.domain.model.RegTag;
import com.nfclick.regtag.domain.repository.RegTagRepository;
import com.nfclick.regtag.infrastructure.persistence.entity.RegTagEntity;
import com.nfclick.regtag.infrastructure.persistence.springdata.RegTagJPARepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class RegTagRepositoryAdapter implements RegTagRepository {

    private final RegTagJPARepository repository;

    public RegTagRepositoryAdapter(RegTagJPARepository repository) {
        this.repository = repository;
    }

    private RegTag toDomain(RegTagEntity e) {
        return new RegTag(e.getRegTagId(), e.getTagUid(), e.getUserEmail(),
                e.getUserPhone(), e.getRegistrationDate());
    }

    @Override
    public RegTag registerTag(RegTag regTag) {
        if (repository.existsByTagUid(regTag.getTagUid())) {
            throw new DuplicateRegTagException(regTag.getTagUid());
        }
        try {
            RegTagEntity saved = repository.save(new RegTagEntity(
                    regTag.getTagUid(),
                    regTag.getUserEmail(),
                    regTag.getUserPhone(),
                    regTag.getRegistrationDate()
            ));
            return toDomain(saved);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateRegTagException(regTag.getTagUid());
        }
    }

    @Override
    public Long deleteByTagUid(String tag_uid) {
        return (long) repository.deleteByTagUid(tag_uid);
    }

    @Override
    public boolean existsByTagUid(String tag_uid) {
        return repository.existsByTagUid(tag_uid);
    }

    @Override
    public List<RegTag> getAllRegTags() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }
}
