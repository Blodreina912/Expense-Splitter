package com.splitter.auth;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TokenService {
    private final SecretKey key;

    public TokenService(@Value("${jwt.secret}") String secret) {
        key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String create(long userId) {
        return Jwts.builder().subject(Long.toString(userId))
                .expiration(new Date(System.currentTimeMillis() + 86_400_000))
                .signWith(key).compact();
    }

    /** Returns the user id from an "Authorization: Bearer ..." header, or throws 401. */
    public long userId(String header) {
        if (header != null && header.startsWith("Bearer ")) {
            try {
                return Long.parseLong(Jwts.parser().verifyWith(key).build()
                        .parseSignedClaims(header.substring(7)).getPayload().getSubject());
            } catch (JwtException | IllegalArgumentException ignored) { }
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in");
    }
}
