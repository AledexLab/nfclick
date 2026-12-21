package com.nfclick.operation.application.service;

import com.nfclick.operation.application.dto.OperationRequest;
import com.nfclick.operation.application.port.RegisteredTagLookup;
import com.nfclick.operation.domain.exception.InvalidOperationException;
import com.nfclick.operation.domain.model.Operation;
import com.nfclick.operation.domain.model.OperationType;
import com.nfclick.operation.domain.model.TagBalance;
import com.nfclick.operation.domain.repository.OperationRepository;
import com.nfclick.operation.domain.repository.TagBalanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OperationService {

    private final RegisteredTagLookup registeredTagLookup;
    private final TagBalanceRepository tagBalanceRepository;
    private final OperationRepository operationRepository;

    public OperationService(RegisteredTagLookup registeredTagLookup,
                            TagBalanceRepository tagBalanceRepository,
                            OperationRepository operationRepository) {
        this.registeredTagLookup = registeredTagLookup;
        this.tagBalanceRepository = tagBalanceRepository;
        this.operationRepository = operationRepository;
    }

    /** Пополнение/списание: меняет tags_balance и пишет строку в operations_table (одна транзакция). */
    @Transactional
    public Operation execute(OperationRequest request) {
        String tagUid = request.tag_uid() == null ? "" : request.tag_uid().trim();
        if (tagUid.isEmpty()) {
            throw new InvalidOperationException("tag_uid", "Tag UID is empty!");
        }
        if (request.operation_count() == null || request.operation_count() <= 0) {
            throw new InvalidOperationException("operation_count", "Count must be greater than zero!");
        }
        OperationType type = OperationType.parse(request.operation_type());

        registeredTagLookup.requireRegistered(tagUid);

        TagBalance balance = tagBalanceRepository.findByTagUidForUpdate(tagUid)
                .orElseGet(() -> tagBalanceRepository.save(TagBalance.createNew(tagUid)));

        Operation operation = balance.apply(type, request.operation_count());

        tagBalanceRepository.save(balance);
        return operationRepository.save(operation);
    }

    @Transactional(readOnly = true)
    public List<Operation> getOperations() {
        return operationRepository.getAllOperations();
    }
}
