package com.nfclick.domain.repository;

import com.nfclick.domain.model.Operation;

import java.util.List;

public interface OperationRepository {

    Operation save(Operation operation);

    List<Operation> getAllOperations();
}
