package com.splitter.group;

import com.splitter.auth.TokenService;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/groups")
public class GroupController {
    record NewGroup(String name) {}
    record NewMember(String email) {}

    private final JdbcTemplate db;
    private final TokenService tokens;
    private final GroupAccess access;

    GroupController(JdbcTemplate db, TokenService tokens, GroupAccess access) {
        this.db = db; this.tokens = tokens; this.access = access;
    }

    @GetMapping
    List<Map<String, Object>> list(@RequestHeader(value = "Authorization", required = false) String auth) {
        return db.queryForList("SELECT g.id, g.name FROM groups g JOIN group_members m ON m.group_id=g.id WHERE m.user_id=? ORDER BY g.id", tokens.userId(auth));
    }

    @PostMapping
    @Transactional
    public Map<String, Long> create(@RequestHeader(value = "Authorization", required = false) String auth, @RequestBody NewGroup g) {
        long user = tokens.userId(auth);
        if (g.name() == null || g.name().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Group name is required");
        Long id = db.queryForObject("INSERT INTO groups(name) VALUES (?) RETURNING id", Long.class, g.name().trim());
        db.update("INSERT INTO group_members VALUES (?,?)", id, user);
        return Map.of("id", id);
    }

    @GetMapping("/{id}/members")
    List<Map<String, Object>> members(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable long id) {
        access.requireMember(auth, id);
        return db.queryForList("SELECT u.id, u.name FROM users u JOIN group_members m ON m.user_id=u.id WHERE m.group_id=? ORDER BY u.id", id);
    }

    @PostMapping("/{id}/members")
    void addMember(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable long id, @RequestBody NewMember m) {
        access.requireMember(auth, id);
        var ids = db.queryForList("SELECT id FROM users WHERE email=?", Long.class, String.valueOf(m.email()).trim().toLowerCase());
        if (ids.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No user with that email");
        db.update("INSERT INTO group_members VALUES (?,?) ON CONFLICT DO NOTHING", id, ids.get(0));
    }
}
