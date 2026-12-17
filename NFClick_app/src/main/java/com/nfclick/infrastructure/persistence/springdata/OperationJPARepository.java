package com.nfclick.infrastructure.persistence.springdata;

import com.nfclick.infrastructure.persistence.entity.OperationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperationJPARepository
        extends JpaRepository<OperationEntity, Long> {
}
