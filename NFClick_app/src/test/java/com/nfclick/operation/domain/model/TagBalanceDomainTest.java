package com.nfclick.operation.domain.model;

import com.nfclick.operation.domain.exception.InsufficientBalanceException;
import com.nfclick.operation.domain.exception.InvalidOperationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TagBalanceDomainTest {

    @Test
    void addAndSubtractKeepBalanceAndHistoryConsistent() {
        TagBalance balance = TagBalance.createNew("tag-1");

        Operation credit = balance.apply(OperationType.ADD, 100);
        Operation debit = balance.apply(OperationType.SUBTRACT, 35);

        assertEquals(100, credit.getOpTimeBalance());
        assertEquals(65, debit.getOpTimeBalance());
        assertEquals(65, balance.getTagBalance());
        assertEquals("tag-1", debit.getTagUid());
    }

    @Test
    void rejectsNegativeBalanceWithoutChangingAggregate() {
        TagBalance balance = TagBalance.restore(1L, "tag-1", 10, LocalDateTime.now());

        assertThrows(InsufficientBalanceException.class,
                () -> balance.apply(OperationType.SUBTRACT, 11));

        assertEquals(10, balance.getTagBalance());
    }

    @Test
    void rejectsNonPositiveOperationsWithoutChangingAggregate() {
        TagBalance balance = TagBalance.createNew("tag-1");

        assertThrows(InvalidOperationException.class, () -> balance.apply(OperationType.ADD, 0));
        assertThrows(InvalidOperationException.class, () -> balance.apply(OperationType.ADD, -1));

        assertEquals(0, balance.getTagBalance());
    }

    @Test
    void rejectsOverflowWithoutChangingAggregate() {
        TagBalance balance = TagBalance.restore(1L, "tag-1", Integer.MAX_VALUE, LocalDateTime.now());

        assertThrows(InvalidOperationException.class, () -> balance.apply(OperationType.ADD, 1));

        assertEquals(Integer.MAX_VALUE, balance.getTagBalance());
    }

    @Test
    void restoreRejectsNegativePersistedBalance() {
        assertThrows(InvalidOperationException.class,
                () -> TagBalance.restore(1L, "tag-1", -1, LocalDateTime.now()));
    }
}
