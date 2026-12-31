package com.locketpay.identity.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class UserDevice {

    private final UUID id;
    private UUID userId;
    private final String fcmToken;
    private DevicePlatform platform;
    private boolean active;
    private final Instant createdAt;
    private Instant updatedAt;

    public UserDevice(
            UUID id,
            UUID userId,
            String fcmToken,
            DevicePlatform platform,
            boolean active,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = Objects.requireNonNull(id);
        this.userId = Objects.requireNonNull(userId);
        this.fcmToken = Objects.requireNonNull(fcmToken);
        this.platform = Objects.requireNonNull(platform);
        this.active = active;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.updatedAt = updatedAt != null ? updatedAt : this.createdAt;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getFcmToken() { return fcmToken; }
    public DevicePlatform getPlatform() { return platform; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
