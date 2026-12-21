package com.nfclick.operation.domain.repository;

import com.nfclick.operation.domain.model.Operation;

import java.util.List;

public interface OperationRepository {

    Operation save(Operation operation);

    List<Operation> getAllOperations();
}
