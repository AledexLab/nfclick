package com.nfclick.operation.infrastructure.persistence.springdata;

import com.nfclick.operation.infrastructure.persistence.entity.BalanceReadEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BalanceReadJpaRepository extends JpaRepository<BalanceReadEntity, String> {
}
