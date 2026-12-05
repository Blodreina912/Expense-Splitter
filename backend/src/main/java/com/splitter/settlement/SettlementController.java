package com.splitter.settlement;

import com.splitter.group.GroupAccess;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/groups/{id}")
public class SettlementController {
    private final JdbcTemplate db;
    private final GroupAccess access;

    SettlementController(JdbcTemplate db, GroupAccess access) { this.db = db; this.access = access; }

    private Map<Long, Long> compute(long group) {
        Map<Long, Long> b = new LinkedHashMap<>();
        access.members(group).forEach(u -> b.put(u, 0L));
        db.query("""
            SELECT user_id, SUM(v) AS v FROM (
              SELECT paid_by AS user_id, amount_paise AS v FROM expenses WHERE group_id=?
              UNION ALL SELECT s.user_id, -s.share_paise FROM expense_splits s JOIN expenses e ON e.id=s.expense_id WHERE e.group_id=?
              UNION ALL SELECT from_user, amount_paise FROM settlements WHERE group_id=?
              UNION ALL SELECT to_user, -amount_paise FROM settlements WHERE group_id=?
            ) t GROUP BY user_id""",
            rs -> { b.put(rs.getLong("user_id"), rs.getLong("v")); }, group, group, group, group);
        return b;
    }

    @GetMapping("/balances")
    Map<Long, Long> balances(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable long id) {
        access.requireMember(auth, id);
        return compute(id);
    }

    @GetMapping("/settlements/suggested")
    List<DebtSimplifier.Payment> suggested(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable long id) {
        access.requireMember(auth, id);
        return DebtSimplifier.simplify(compute(id));
    }

    @PostMapping("/settlements")
    void record(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable long id, @RequestBody DebtSimplifier.Payment p) {
        long user = access.requireMember(auth, id);
        if (user != p.from() && user != p.to())
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the payer or receiver can record this");
        if (!DebtSimplifier.simplify(compute(id)).contains(p))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Balances changed, refresh and try again");
        db.update("INSERT INTO settlements(group_id,from_user,to_user,amount_paise) VALUES (?,?,?,?)", id, p.from(), p.to(), p.amountPaise());
    }
}
