package com.splitter.expense;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Splits {
    private Splits() {}

    /**
     * EQUAL ignores values. EXACT values are paise. PERCENT values are basis points (100% = 10000).
     * Leftover paise from rounding go one each to the first members.
     */
    public static Map<Long, Long> split(long total, String type, List<Long> users, Map<Long, Long> values) {
        if (total <= 0 || total > 1_000_000_000_000L || users.isEmpty()) throw new IllegalArgumentException("Invalid amount or members");
        Map<Long, Long> out = new LinkedHashMap<>();
        if ("EQUAL".equals(type)) {
            for (Long u : users) out.put(u, total / users.size());
        } else if ("EXACT".equals(type) || "PERCENT".equals(type)) {
            long target = "EXACT".equals(type) ? total : 10_000;
            long sum = 0;
            for (Long u : users) {
                Long v = values == null ? null : values.get(u);
                if (v == null || v < 0 || v > target) throw new IllegalArgumentException("Missing or invalid share");
                sum += v;
                out.put(u, "EXACT".equals(type) ? v : total * v / 10_000);
            }
            if (sum != target) throw new IllegalArgumentException("Shares must add up to the total (or 100%)");
        } else throw new IllegalArgumentException("Unknown split type");
        long left = total - out.values().stream().mapToLong(Long::longValue).sum();
        for (Long u : users) {
            if (left == 0) break;
            if ("PERCENT".equals(type) && values.get(u) == 0) continue;
            out.merge(u, 1L, Long::sum);
            left--;
        }
        return out;
    }
}
