package com.locketpay.identity.presentation.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.locketpay.identity.domain.model.DevicePlatform;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Map;

public final class UserProfileDtos {

    private UserProfileDtos() {}

    public record AvatarPresignedUploadRequest(
            @NotBlank String contentType,
            @Min(1) @Max(524288) long contentLength
    ) {}

    public record AvatarPresignedUploadResponse(
            String uploadUrl,
            Map<String, String> fields,
            String avatarKey,
            Instant expiresAt
    ) {}

    public static class UpdateProfileRequest {
        @Size(min = 1, max = 100)
        private String displayName;
        private String avatarUrl;
        private boolean avatarUrlProvided;
        private String avatarKey;
        private Boolean acceptTier2Consent;

        public String getDisplayName() { return displayName; }
        public void setDisplayName(String displayName) { this.displayName = displayName; }

        public String getAvatarUrl() { return avatarUrl; }

        @JsonSetter("avatarUrl")
        public void setAvatarUrl(String avatarUrl) {
            this.avatarUrl = avatarUrl;
            this.avatarUrlProvided = true;
        }

        public boolean isAvatarUrlProvided() { return avatarUrlProvided; }

        public String getAvatarKey() { return avatarKey; }
        public void setAvatarKey(String avatarKey) { this.avatarKey = avatarKey; }

        public Boolean getAcceptTier2Consent() { return acceptTier2Consent; }
        public void setAcceptTier2Consent(Boolean acceptTier2Consent) { this.acceptTier2Consent = acceptTier2Consent; }
    }

    public record UpsertDeviceRequest(
            @NotBlank String fcmToken,
            @NotNull DevicePlatform platform
    ) {}

    public record DeviceResponse(
            DevicePlatform platform,
            boolean isActive
    ) {}
}
