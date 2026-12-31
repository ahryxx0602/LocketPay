package com.locketpay.identity.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class AuthToken {

    private final UUID id;
    private final UUID userId;
    private final AuthTokenType tokenType;
    private final String tokenHash;
    private final Instant expiresAt;
    private Instant usedAt;
    private final Instant createdAt;

    public AuthToken(
            UUID id,
            UUID userId,
            AuthTokenType tokenType,
            String tokenHash,
            Instant expiresAt,
            Instant usedAt,
            Instant createdAt
    ) {
        this.id = Objects.requireNonNull(id);
        this.userId = Objects.requireNonNull(userId);
        this.tokenType = Objects.requireNonNull(tokenType);
        this.tokenHash = Objects.requireNonNull(tokenHash);
        this.expiresAt = Objects.requireNonNull(expiresAt);
        this.usedAt = usedAt;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }

    public static AuthToken issue(UUID userId, AuthTokenType type, String tokenHash, Instant expiresAt, Instant now) {
        return new AuthToken(UUID.randomUUID(), userId, type, tokenHash, expiresAt, null, now);
    }

    public boolean isUsableAt(Instant now) {
        return usedAt == null && expiresAt.isAfter(now);
    }

    public void markUsed(Instant now) {
        this.usedAt = now;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public AuthTokenType getTokenType() { return tokenType; }
    public String getTokenHash() { return tokenHash; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getUsedAt() { return usedAt; }
    public Instant getCreatedAt() { return createdAt; }
}
