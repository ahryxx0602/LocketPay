package com.locketpay.identity.infrastructure.persistence;

import com.locketpay.identity.domain.model.AccountStatus;
import com.locketpay.identity.domain.model.AuthProvider;
import com.locketpay.identity.domain.model.SystemRole;
import com.locketpay.identity.domain.model.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
public class UserJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String email;

    @Column(name = "email_verified_at")
    private Instant emailVerifiedAt;

    @Column(name = "password_hash")
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "auth_provider", nullable = false)
    private AuthProvider authProvider;

    @Column(name = "google_sub")
    private String googleSub;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(name = "avatar_key")
    private String avatarKey;

    @Enumerated(EnumType.STRING)
    @Column(name = "system_role", nullable = false)
    private SystemRole systemRole;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status;

    @Column(name = "tier2_multimodal_consent_at")
    private Instant tier2MultimodalConsentAt;

    @Column(name = "token_version", nullable = false)
    private int tokenVersion;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected UserJpaEntity() {}

    public static UserJpaEntity fromDomain(User u) {
        UserJpaEntity e = new UserJpaEntity();
        e.id = u.getId();
        e.email = u.getEmail();
        e.emailVerifiedAt = u.getEmailVerifiedAt();
        e.passwordHash = u.getPasswordHash();
        e.authProvider = u.getAuthProvider();
        e.googleSub = u.getGoogleSub();
        e.displayName = u.getDisplayName();
        e.avatarUrl = u.getAvatarUrl();
        e.avatarKey = u.getAvatarKey();
        e.systemRole = u.getSystemRole();
        e.status = u.getStatus();
        e.tier2MultimodalConsentAt = u.getTier2MultimodalConsentAt();
        e.tokenVersion = u.getTokenVersion();
        e.deletedAt = u.getDeletedAt();
        e.createdAt = u.getCreatedAt();
        e.updatedAt = u.getUpdatedAt();
        return e;
    }

    public User toDomain() {
        return new User(
                id,
                email,
                emailVerifiedAt,
                passwordHash,
                authProvider,
                googleSub,
                displayName,
                avatarUrl,
                avatarKey,
                systemRole,
                status,
                tier2MultimodalConsentAt,
                tokenVersion,
                deletedAt,
                createdAt,
                updatedAt
        );
    }
}
