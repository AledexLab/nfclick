package com.nfclick.infrastructure.persistence.springdata;

import com.nfclick.infrastructure.persistence.entity.TagScanEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagScanJPARepository
        extends JpaRepository<TagScanEntity, Long> {
}
