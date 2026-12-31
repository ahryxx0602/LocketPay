package com.locketpay.identity.infrastructure.persistence;

import com.locketpay.identity.domain.model.RefreshToken;
import com.locketpay.identity.domain.model.RefreshTokenStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_tokens")
public class RefreshTokenJpaEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "family_id", nullable = false)
    private UUID familyId;

    @Column(name = "token_hash", nullable = false, unique = true)
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RefreshTokenStatus status;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected RefreshTokenJpaEntity() {}

    public static RefreshTokenJpaEntity fromDomain(RefreshToken t) {
        RefreshTokenJpaEntity e = new RefreshTokenJpaEntity();
        e.id = t.getId();
        e.userId = t.getUserId();
        e.familyId = t.getFamilyId();
        e.tokenHash = t.getTokenHash();
        e.status = t.getStatus();
        e.expiresAt = t.getExpiresAt();
        e.createdAt = t.getCreatedAt();
        return e;
    }

    public RefreshToken toDomain() {
        return new RefreshToken(id, userId, familyId, tokenHash, status, expiresAt, createdAt);
    }
}
