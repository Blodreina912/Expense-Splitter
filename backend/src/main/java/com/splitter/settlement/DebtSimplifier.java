package com.splitter.settlement;

import java.util.*;

public final class DebtSimplifier {
    private DebtSimplifier() {}

    public record Payment(long from, long to, long amountPaise) {}

    /** Balances: positive means the user is owed money. They must sum to zero. */
    public static List<Payment> simplify(Map<Long, Long> balances) {
        var creditors = new PriorityQueue<long[]>((a, b) -> Long.compare(b[1], a[1]));
        var debtors = new PriorityQueue<long[]>((a, b) -> Long.compare(b[1], a[1]));
        balances.forEach((user, bal) -> {
            if (bal > 0) creditors.add(new long[]{user, bal});
            if (bal < 0) debtors.add(new long[]{user, -bal});
        });
        List<Payment> out = new ArrayList<>();
        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            long[] c = creditors.poll(), d = debtors.poll();
            long pay = Math.min(c[1], d[1]);
            out.add(new Payment(d[0], c[0], pay));
            c[1] -= pay;
            d[1] -= pay;
            if (c[1] > 0) creditors.add(c);
            if (d[1] > 0) debtors.add(d);
        }
        return out;
    }
}
