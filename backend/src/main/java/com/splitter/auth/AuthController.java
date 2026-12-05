package com.splitter.auth;

import java.util.Map;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    record Credentials(String name, String email, String password) {}

    private final JdbcTemplate db;
    private final TokenService tokens;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    AuthController(JdbcTemplate db, TokenService tokens) { this.db = db; this.tokens = tokens; }

    @PostMapping("/register")
    Map<String, String> register(@RequestBody Credentials c) {
        if (c.name() == null || c.name().isBlank() || c.email() == null || c.email().isBlank()
                || c.password() == null || c.password().length() < 8)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name, email and an 8+ character password are required");
        try {
            Long id = db.queryForObject("INSERT INTO users(name,email,password_hash) VALUES (?,?,?) RETURNING id",
                    Long.class, c.name().trim(), c.email().trim().toLowerCase(), encoder.encode(c.password()));
            return Map.of("token", tokens.create(id));
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
    }

    @PostMapping("/login")
    Map<String, String> login(@RequestBody Credentials c) {
        if (c.email() != null && c.password() != null) {
            var rows = db.queryForList("SELECT id, password_hash FROM users WHERE email=?", c.email().trim().toLowerCase());
            if (!rows.isEmpty() && encoder.matches(c.password(), (String) rows.get(0).get("password_hash")))
                return Map.of("token", tokens.create(((Number) rows.get(0).get("id")).longValue()));
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password");
    }
}
