package com.nfclick.operation.application.service;

import com.nfclick.operation.application.dto.OperationRequest;
import com.nfclick.operation.application.port.OperationOutbox;
import com.nfclick.operation.application.port.RegisteredTagLookup;
import com.nfclick.operation.domain.exception.RegisteredTagNotFoundException;
import com.nfclick.operation.domain.model.Operation;
import com.nfclick.operation.domain.model.TagBalance;
import com.nfclick.operation.domain.repository.OperationRepository;
import com.nfclick.operation.domain.repository.TagBalanceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OperationServiceTest {

    @Mock
    private RegisteredTagLookup registeredTagLookup;
    @Mock
    private TagBalanceRepository tagBalanceRepository;
    @Mock
    private OperationRepository operationRepository;
    @Mock
    private OperationOutbox operationOutbox;
    @InjectMocks
    private OperationService operationService;

    @Test
    void executesOperationThroughWalletAggregate() {
        TagBalance balance = TagBalance.restore(7L, "tag-1", 25, LocalDateTime.now());
        when(tagBalanceRepository.findByTagUidForUpdate("tag-1")).thenReturn(Optional.of(balance));
        when(operationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Operation operation = operationService.execute(new OperationRequest(" tag-1 ", "SUBTRACT", 5));

        verify(registeredTagLookup).requireRegistered("tag-1");
        verify(tagBalanceRepository).save(balance);
        verify(operationRepository).save(operation);
        verify(operationOutbox).save(anyString(), eq("OperationExecuted"), anyString(), any());
        assertEquals(20, balance.getTagBalance());
        assertEquals(20, operation.getOpTimeBalance());
    }

    @Test
    void unknownRegisteredTagDoesNotReadOrChangeWallet() {
        doThrow(new RegisteredTagNotFoundException("missing"))
                .when(registeredTagLookup).requireRegistered("missing");

        assertThrows(RegisteredTagNotFoundException.class, () -> operationService.execute(
                new OperationRequest("missing", "ADD", 5)));

        verifyNoInteractions(tagBalanceRepository, operationRepository);
    }
}
