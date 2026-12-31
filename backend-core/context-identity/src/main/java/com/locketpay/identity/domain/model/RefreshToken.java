package com.locketpay.identity.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class RefreshToken {

    private final UUID id;
    private final UUID userId;
    private final UUID familyId;
    private final String tokenHash;
    private RefreshTokenStatus status;
    private final Instant expiresAt;
    private final Instant createdAt;

    public RefreshToken(
            UUID id,
            UUID userId,
            UUID familyId,
            String tokenHash,
            RefreshTokenStatus status,
            Instant expiresAt,
            Instant createdAt
    ) {
        this.id = Objects.requireNonNull(id);
        this.userId = Objects.requireNonNull(userId);
        this.familyId = Objects.requireNonNull(familyId);
        this.tokenHash = Objects.requireNonNull(tokenHash);
        this.status = Objects.requireNonNull(status);
        this.expiresAt = Objects.requireNonNull(expiresAt);
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }

    public static RefreshToken issue(UUID userId, UUID familyId, String tokenHash, Instant expiresAt, Instant now) {
        return new RefreshToken(
                UUID.randomUUID(),
                userId,
                familyId != null ? familyId : UUID.randomUUID(),
                tokenHash,
                RefreshTokenStatus.ACTIVE,
                expiresAt,
                now
        );
    }

    public boolean isRotated() {
        return status == RefreshTokenStatus.ROTATED;
    }

    public boolean isActiveAt(Instant now) {
        return status == RefreshTokenStatus.ACTIVE && expiresAt.isAfter(now);
    }

    public void markRotated() {
        this.status = RefreshTokenStatus.ROTATED;
    }

    public void markRevoked() {
        this.status = RefreshTokenStatus.REVOKED;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public UUID getFamilyId() { return familyId; }
    public String getTokenHash() { return tokenHash; }
    public RefreshTokenStatus getStatus() { return status; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getCreatedAt() { return createdAt; }
}
