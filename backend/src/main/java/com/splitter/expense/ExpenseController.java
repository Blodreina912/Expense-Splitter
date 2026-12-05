package com.splitter.expense;

import com.splitter.group.GroupAccess;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/groups/{id}/expenses")
public class ExpenseController {
    record NewExpense(String description, long amountPaise, long paidBy, String type, Map<Long, Long> values) {}

    private final JdbcTemplate db;
    private final GroupAccess access;

    ExpenseController(JdbcTemplate db, GroupAccess access) { this.db = db; this.access = access; }

    @GetMapping
    List<Map<String, Object>> list(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable long id) {
        access.requireMember(auth, id);
        return db.queryForList("SELECT e.id, e.description, e.amount_paise AS \"amountPaise\", u.name AS \"paidBy\" FROM expenses e JOIN users u ON u.id=e.paid_by WHERE e.group_id=? ORDER BY e.id DESC", id);
    }

    @PostMapping
    @Transactional
    public void add(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable long id, @RequestBody NewExpense e) {
        access.requireMember(auth, id);
        var members = access.members(id);
        if (e.description() == null || e.description().isBlank() || !members.contains(e.paidBy()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Description and a valid payer are required");
        Map<Long, Long> shares;
        try {
            shares = Splits.split(e.amountPaise(), e.type(), members, e.values());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
        Long expense = db.queryForObject("INSERT INTO expenses(group_id,paid_by,description,amount_paise) VALUES (?,?,?,?) RETURNING id",
                Long.class, id, e.paidBy(), e.description().trim(), e.amountPaise());
        shares.forEach((user, share) -> db.update("INSERT INTO expense_splits VALUES (?,?,?)", expense, user, share));
    }
}
