package com.attendme.config;

import com.attendme.entity.Role;
import com.attendme.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey key;
    private final Duration validity;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-minutes:60}") long expirationMinutes) {
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("يجب ألا يقل طول مفتاح التشفير app.jwt.secret (JWT_SECRET) عن 32 حرفاً");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.validity = Duration.ofMinutes(expirationMinutes);
    }

    public String generateToken(User user) {
        return generateToken(user, validity);
    }

    public String generateToken(User user, Duration validFor) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim("name", user.getFullName())
                .claim("role", user.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(validFor)))
                .signWith(key)
                .compact();
    }

    public AuthUser parse(String token) throws JwtException {
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return new AuthUser(Long.valueOf(claims.getSubject()),
                claims.get("name", String.class),
                Role.valueOf(claims.get("role", String.class)));
    }

    public long getValiditySeconds() {
        return validity.toSeconds();
    }
}
