package com.splitter.settlement;

import static org.junit.jupiter.api.Assertions.*;

import com.splitter.expense.Splits;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DebtSimplifierTest {
    @Test
    void settlesEveryone() {
        var payments = DebtSimplifier.simplify(Map.of(1L, 1200L, 2L, -800L, 3L, -400L));
        assertEquals(2, payments.size());
        assertEquals(1200, payments.stream().mapToLong(DebtSimplifier.Payment::amountPaise).sum());
    }

    @Test
    void equalSplitKeepsEveryPaisa() {
        var s = Splits.split(100, "EQUAL", List.of(1L, 2L, 3L), null);
        assertEquals(Map.of(1L, 34L, 2L, 33L, 3L, 33L), s);
    }

    @Test
    void rejectsBadPercentages() {
        assertThrows(IllegalArgumentException.class,
                () -> Splits.split(100, "PERCENT", List.of(1L, 2L), Map.of(1L, 5000L, 2L, 4000L)));
    }
}
