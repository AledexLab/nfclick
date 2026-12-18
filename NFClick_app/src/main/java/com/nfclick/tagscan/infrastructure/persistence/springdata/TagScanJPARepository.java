package com.nfclick.tagscan.infrastructure.persistence.springdata;

import com.nfclick.tagscan.infrastructure.persistence.entity.TagScanEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagScanJPARepository
        extends JpaRepository<TagScanEntity, Long> {
}
