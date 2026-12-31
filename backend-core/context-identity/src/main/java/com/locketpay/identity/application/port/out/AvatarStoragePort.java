package com.locketpay.identity.application.port.out;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public interface AvatarStoragePort {
    record PresignedPostPolicy(String uploadUrl, Map<String, String> fields, String avatarKey, Instant expiresAt) {}

    PresignedPostPolicy createPresignedUpload(UUID userId, String contentType, long contentLength);
    boolean verifyUploadedObjectAndActivateTag(UUID userId, String avatarKey);
}
