package com.locketpay.identity.infrastructure.persistence;

import com.locketpay.identity.domain.model.AuthToken;
import com.locketpay.identity.domain.model.AuthTokenType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "auth_tokens")
public class AuthTokenJpaEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "token_type", nullable = false)
    private AuthTokenType tokenType;

    @Column(name = "token_hash", nullable = false, unique = true)
    private String tokenHash;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "used_at")
    private Instant usedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected AuthTokenJpaEntity() {}

    public static AuthTokenJpaEntity fromDomain(AuthToken t) {
        AuthTokenJpaEntity e = new AuthTokenJpaEntity();
        e.id = t.getId();
        e.userId = t.getUserId();
        e.tokenType = t.getTokenType();
        e.tokenHash = t.getTokenHash();
        e.expiresAt = t.getExpiresAt();
        e.usedAt = t.getUsedAt();
        e.createdAt = t.getCreatedAt();
        return e;
    }

    public AuthToken toDomain() {
        return new AuthToken(id, userId, tokenType, tokenHash, expiresAt, usedAt, createdAt);
    }
}
