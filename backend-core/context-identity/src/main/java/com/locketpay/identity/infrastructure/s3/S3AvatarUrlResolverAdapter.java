package com.locketpay.identity.infrastructure.s3;

import com.locketpay.identity.application.port.out.AvatarUrlResolverPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.time.Duration;

/**
 * Resolves DTO avatarUrl dynamically via S3 Presigned GET (when avatar_key != null)
 * or returns the OAuth avatar_url directly (when avatar_key == null).
 */
@Component
public class S3AvatarUrlResolverAdapter implements AvatarUrlResolverPort {

    private final S3Presigner s3Presigner;
    private final String avatarsBucket;
    private final long presignedGetTtlMinutes;

    public S3AvatarUrlResolverAdapter(
            S3Presigner s3Presigner,
            @Value("${locketpay.aws.avatars-bucket}") String avatarsBucket,
            @Value("${locketpay.aws.avatar-presigned-get-ttl-minutes:60}") long presignedGetTtlMinutes
    ) {
        this.s3Presigner = s3Presigner;
        this.avatarsBucket = avatarsBucket;
        this.presignedGetTtlMinutes = Math.max(1L, presignedGetTtlMinutes);
    }

    @Override
    public String resolve(String avatarKey, String oauthAvatarUrl) {
        if (avatarKey == null || avatarKey.isBlank()) {
            return oauthAvatarUrl;
        }
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(avatarsBucket)
                .key(avatarKey)
                .build();
        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(presignedGetTtlMinutes))
                .getObjectRequest(getObjectRequest)
                .build();
        return s3Presigner.presignGetObject(presignRequest).url().toString();
    }
}
