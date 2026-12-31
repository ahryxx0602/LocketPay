package com.locketpay.identity.domain.model;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * User Aggregate Root (pure Java domain — zero Spring/JPA/Jackson dependencies).
 */
public class User {

    private static final Pattern AVATAR_KEY_PATTERN = Pattern.compile(
            "^avatars/[0-9a-f-]{36}/[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}\\.webp$"
    );

    private final UUID id;
    private String email;
    private Instant emailVerifiedAt;
    private String passwordHash;
    private AuthProvider authProvider;
    private String googleSub;
    private String displayName;
    private String avatarUrl;
    private String avatarKey;
    private SystemRole systemRole;
    private AccountStatus status;
    private Instant tier2MultimodalConsentAt;
    private int tokenVersion;
    private Instant deletedAt;
    private final Instant createdAt;
    private Instant updatedAt;

    public User(
            UUID id,
            String email,
            Instant emailVerifiedAt,
            String passwordHash,
            AuthProvider authProvider,
            String googleSub,
            String displayName,
            String avatarUrl,
            String avatarKey,
            SystemRole systemRole,
            AccountStatus status,
            Instant tier2MultimodalConsentAt,
            int tokenVersion,
            Instant deletedAt,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.email = normalizeEmail(email);
        this.emailVerifiedAt = emailVerifiedAt;
        this.passwordHash = passwordHash;
        this.authProvider = Objects.requireNonNull(authProvider, "authProvider must not be null");
        this.googleSub = googleSub;
        this.displayName = validateDisplayName(displayName);
        this.avatarUrl = avatarUrl;
        this.avatarKey = avatarKey;
        this.systemRole = Objects.requireNonNull(systemRole, "systemRole must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.tier2MultimodalConsentAt = tier2MultimodalConsentAt;
        this.tokenVersion = Math.max(1, tokenVersion);
        this.deletedAt = deletedAt;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.updatedAt = updatedAt != null ? updatedAt : this.createdAt;
        validateInvariants();
    }

    public static User registerLocal(String email, String passwordHash, String displayName, Instant now) {
        Objects.requireNonNull(passwordHash, "passwordHash required for LOCAL");
        return new User(
                UUID.randomUUID(),
                email,
                null,
                passwordHash,
                AuthProvider.LOCAL,
                null,
                displayName,
                null,
                null,
                SystemRole.USER,
                AccountStatus.ACTIVE,
                null,
                1,
                null,
                now,
                now
        );
    }

    public static User registerGoogle(String email, String googleSub, String displayName, String avatarUrl, Instant now) {
        Objects.requireNonNull(googleSub, "googleSub required for GOOGLE");
        return new User(
                UUID.randomUUID(),
                email,
                now,
                null,
                AuthProvider.GOOGLE,
                googleSub,
                displayName,
                avatarUrl,
                null,
                SystemRole.USER,
                AccountStatus.ACTIVE,
                null,
                1,
                null,
                now,
                now
        );
    }

    public static String normalizeEmail(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Email must not be null");
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty() || normalized.length() > 255) {
            throw new IllegalArgumentException("Invalid email length");
        }
        return normalized;
    }

    private static String validateDisplayName(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("displayName must not be null");
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.length() > 100) {
            throw new IllegalArgumentException("displayName must be 1..100 characters");
        }
        return trimmed;
    }

    private void validateInvariants() {
        if (deletedAt == null) {
            if (authProvider == AuthProvider.LOCAL && (passwordHash == null || googleSub != null)) {
                throw new IllegalStateException("LOCAL user must have passwordHash and null googleSub");
            }
            if (authProvider == AuthProvider.GOOGLE && (googleSub == null || passwordHash != null)) {
                throw new IllegalStateException("GOOGLE user must have googleSub and null passwordHash");
            }
        }
        if (avatarKey != null && avatarUrl != null) {
            throw new IllegalStateException("avatarKey and avatarUrl are mutually exclusive");
        }
        if (avatarKey != null && !AVATAR_KEY_PATTERN.matcher(avatarKey).matches()) {
            throw new IllegalArgumentException("Invalid avatarKey format");
        }
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public boolean isActive() {
        return deletedAt == null && status == AccountStatus.ACTIVE;
    }

    public boolean isEmailVerified() {
        return emailVerifiedAt != null;
    }

    public void markEmailVerified(Instant now) {
        if (this.emailVerifiedAt == null) {
            this.emailVerifiedAt = now;
            this.updatedAt = now;
        }
    }

    public void resetPassword(String newPasswordHash, Instant now) {
        if (this.authProvider != AuthProvider.LOCAL || isDeleted()) {
            throw new IllegalStateException("Password reset only allowed for active LOCAL user");
        }
        this.passwordHash = Objects.requireNonNull(newPasswordHash);
        this.tokenVersion += 1;
        this.updatedAt = now;
    }

    public void takeoverByGoogle(String googleSub, String oauthAvatarUrl, Instant now) {
        this.passwordHash = null;
        this.authProvider = AuthProvider.GOOGLE;
        this.googleSub = Objects.requireNonNull(googleSub);
        if (this.emailVerifiedAt == null) {
            this.emailVerifiedAt = now;
        }
        if (this.avatarKey == null && this.avatarUrl == null && oauthAvatarUrl != null) {
            this.avatarUrl = oauthAvatarUrl;
        }
        this.tokenVersion += 1;
        this.updatedAt = now;
        validateInvariants();
    }

    public void updateDisplayName(String displayName, Instant now) {
        this.displayName = validateDisplayName(displayName);
        this.updatedAt = now;
    }

    /**
     * Switches to an uploaded S3 avatar key (clears avatarUrl per ADR-04 Amendment 02).
     * Returns the previous avatarKey if it changed and needs S3 cleanup.
     */
    public String updateUploadedAvatarKey(String newAvatarKey, Instant now) {
        Objects.requireNonNull(newAvatarKey, "newAvatarKey must not be null");
        if (!AVATAR_KEY_PATTERN.matcher(newAvatarKey).matches()) {
            throw new IllegalArgumentException("Invalid avatarKey format");
        }
        String oldKey = (this.avatarKey != null && !this.avatarKey.equals(newAvatarKey)) ? this.avatarKey : null;
        this.avatarKey = newAvatarKey;
        this.avatarUrl = null;
        this.updatedAt = now;
        validateInvariants();
        return oldKey;
    }

    /**
     * Switches to an OAuth HTTPS allowlist URL (or null to remove avatar).
     * Returns the previous avatarKey if it existed and needs S3 cleanup.
     */
    public String updateOAuthAvatarUrl(String newAvatarUrl, Instant now) {
        String oldKey = this.avatarKey;
        this.avatarKey = null;
        this.avatarUrl = newAvatarUrl;
        this.updatedAt = now;
        validateInvariants();
        return oldKey;
    }

    public void updateTier2Consent(boolean accept, Instant now) {
        if (accept) {
            if (this.tier2MultimodalConsentAt == null) {
                this.tier2MultimodalConsentAt = now;
            }
        } else {
            this.tier2MultimodalConsentAt = null;
        }
        this.updatedAt = now;
    }

    public void incrementTokenVersion(Instant now) {
        this.tokenVersion += 1;
        this.updatedAt = now;
    }

    /**
     * Soft-deletes and anonymizes PII per REQ-IAM-03. Returns old avatarKey if S3 cleanup is needed.
     */
    public String markDeleted(Instant now) {
        if (this.systemRole == SystemRole.SYSTEM_ADMIN) {
            throw new IllegalStateException("SYSTEM_ADMIN cannot self-delete");
        }
        String oldAvatarKey = this.avatarKey;
        this.deletedAt = now;
        this.email = "deleted_" + this.id + "@deleted.local";
        this.displayName = "Người dùng đã xóa";
        this.passwordHash = null;
        this.googleSub = null;
        this.avatarUrl = null;
        this.avatarKey = null;
        this.tier2MultimodalConsentAt = null;
        this.tokenVersion += 1;
        this.updatedAt = now;
        return oldAvatarKey;
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public Instant getEmailVerifiedAt() { return emailVerifiedAt; }
    public String getPasswordHash() { return passwordHash; }
    public AuthProvider getAuthProvider() { return authProvider; }
    public String getGoogleSub() { return googleSub; }
    public String getDisplayName() { return displayName; }
    public String getAvatarUrl() { return avatarUrl; }
    public String getAvatarKey() { return avatarKey; }
    public SystemRole getSystemRole() { return systemRole; }
    public AccountStatus getStatus() { return status; }
    public Instant getTier2MultimodalConsentAt() { return tier2MultimodalConsentAt; }
    public int getTokenVersion() { return tokenVersion; }
    public Instant getDeletedAt() { return deletedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
