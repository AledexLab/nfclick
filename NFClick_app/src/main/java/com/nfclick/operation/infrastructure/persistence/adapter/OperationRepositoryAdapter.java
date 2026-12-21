package com.nfclick.operation.infrastructure.persistence.adapter;

import com.nfclick.operation.domain.model.Operation;
import com.nfclick.operation.domain.model.OperationType;
import com.nfclick.operation.domain.repository.OperationRepository;
import com.nfclick.operation.infrastructure.persistence.entity.OperationEntity;
import com.nfclick.operation.infrastructure.persistence.springdata.OperationJPARepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OperationRepositoryAdapter implements OperationRepository {

    private final OperationJPARepository repository;

    public OperationRepositoryAdapter(OperationJPARepository repository) {
        this.repository = repository;
    }

    private Operation toDomain(OperationEntity e) {
        return Operation.restore(e.getOperationId(), e.getTagUid(), e.getOperationCount(),
                OperationType.valueOf(e.getOperationType()), e.getOpTimeBalance(), e.getOperationDate());
    }

    @Override
    public Operation save(Operation o) {
        OperationEntity saved = repository.save(new OperationEntity(
                o.getTagUid(),
                o.getOperationCount(),
                o.getOperationType().name(),
                o.getOpTimeBalance(),
                o.getOperationDate()
        ));
        return toDomain(saved);
    }

    @Override
    public List<Operation> getAllOperations() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }
}
