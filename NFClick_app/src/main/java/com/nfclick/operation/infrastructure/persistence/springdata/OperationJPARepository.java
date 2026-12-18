package com.nfclick.operation.infrastructure.persistence.springdata;

import com.nfclick.operation.infrastructure.persistence.entity.OperationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperationJPARepository
        extends JpaRepository<OperationEntity, Long> {
}
