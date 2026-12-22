package com.nfclick.operation.infrastructure.persistence.adapter;

import com.nfclick.operation.application.port.BalanceReadQuery;
import com.nfclick.operation.infrastructure.persistence.springdata.BalanceReadJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class BalanceReadQueryAdapter implements BalanceReadQuery {
    private final BalanceReadJpaRepository repository;

    public BalanceReadQueryAdapter(BalanceReadJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<ReadBalance> findByTagUid(String tagUid) {
        return repository.findById(tagUid)
                .map(entity -> new ReadBalance(entity.getTagUid(), entity.getBalance(), entity.getUpdatedAt()));
    }
}
