package com.splitter.group;

import com.splitter.auth.TokenService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GroupAccess {
    private final JdbcTemplate db;
    private final TokenService tokens;

    GroupAccess(JdbcTemplate db, TokenService tokens) { this.db = db; this.tokens = tokens; }

    public List<Long> members(long groupId) {
        return db.queryForList("SELECT user_id FROM group_members WHERE group_id=? ORDER BY user_id", Long.class, groupId);
    }

    public long requireMember(String header, long groupId) {
        long user = tokens.userId(header);
        if (!members(groupId).contains(user))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a member of this group");
        return user;
    }
}
