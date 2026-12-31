package com.locketpay.identity.infrastructure.security;

import com.locketpay.identity.application.port.out.JwtProviderPort;
import com.locketpay.identity.domain.model.SystemRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Component
public class JwtProviderAdapter implements JwtProviderPort {

    private final SecretKey signingKey;
    private final long accessTtlSeconds;

    public JwtProviderAdapter(
            @Value("${locketpay.jwt.secret}") String secret,
            @Value("${locketpay.jwt.access-ttl-seconds:900}") long accessTtlSeconds
    ) {
        byte[] raw = secret.getBytes(StandardCharsets.UTF_8);
        byte[] keyBytes = raw.length >= 32 ? raw : sha256(raw);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.accessTtlSeconds = Math.min(900L, Math.max(60L, accessTtlSeconds));
    }

    private static byte[] sha256(byte[] input) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(input);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public String generateAccessToken(UUID userId, int tokenVersion, SystemRole systemRole) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(userId.toString())
                .claim("tv", tokenVersion)
                .claim("role", systemRole.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(accessTtlSeconds)))
                .signWith(signingKey)
                .compact();
    }

    @Override
    public Optional<JwtClaims> parseAndValidate(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            UUID userId = UUID.fromString(claims.getSubject());
            Integer tv = claims.get("tv", Integer.class);
            String roleStr = claims.get("role", String.class);
            if (tv == null || roleStr == null) {
                return Optional.empty();
            }
            return Optional.of(new JwtClaims(userId, tv, SystemRole.valueOf(roleStr)));
        } catch (JwtException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }
}
