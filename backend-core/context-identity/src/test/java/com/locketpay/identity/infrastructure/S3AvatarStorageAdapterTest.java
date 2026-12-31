package com.locketpay.identity.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.locketpay.identity.application.port.out.AvatarStoragePort;
import com.locketpay.identity.infrastructure.s3.S3AvatarStorageAdapter;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectTaggingRequest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class S3AvatarStorageAdapterTest {

    @Test
    void createPresignedUpload_generatesValidSigV4Fields() {
        S3Client s3 = mock(S3Client.class);
        S3AvatarStorageAdapter adapter = new S3AvatarStorageAdapter(
                s3,
                StaticCredentialsProvider.create(AwsBasicCredentials.create("AKIAEXAMPLEKEY", "secret-example-key")),
                new ObjectMapper(),
                "ap-south-1",
                "locketpay-avatars-dev"
        );
        UUID userId = UUID.randomUUID();
        AvatarStoragePort.PresignedPostPolicy policy = adapter.createPresignedUpload(userId, "image/webp", 128_000L);

        assertEquals("https://s3.ap-south-1.amazonaws.com/locketpay-avatars-dev", policy.uploadUrl());
        assertTrue(policy.avatarKey().startsWith("avatars/" + userId + "/"));
        assertTrue(policy.avatarKey().endsWith(".webp"));
        assertEquals("image/webp", policy.fields().get("Content-Type"));
        assertEquals("AWS4-HMAC-SHA256", policy.fields().get("X-Amz-Algorithm"));
        assertNotNull(policy.fields().get("Policy"));
        assertNotNull(policy.fields().get("X-Amz-Signature"));
    }

    @Test
    void verifyUploadedObject_rejectsBadFormatWrongMimeOrOversize_andActivatesValid() {
        S3Client s3 = mock(S3Client.class);
        S3AvatarStorageAdapter adapter = new S3AvatarStorageAdapter(
                s3,
                StaticCredentialsProvider.create(AwsBasicCredentials.create("AKIAEXAMPLEKEY", "secret-example-key")),
                new ObjectMapper(),
                "ap-south-1",
                "locketpay-avatars-dev"
        );
        UUID userId = UUID.randomUUID();

        // Invalid UUIDv4 key must fail before touching S3
        assertFalse(adapter.verifyUploadedObjectAndActivateTag(userId, "avatars/" + userId + "/not-a-uuid.webp"));
        verifyNoInteractions(s3);

        String validKey = "avatars/" + userId + "/11111111-1111-4111-8111-111111111111.webp";

        when(s3.headObject(any(HeadObjectRequest.class)))
                .thenReturn(HeadObjectResponse.builder().contentType("image/png").contentLength(1000L).build());
        assertFalse(adapter.verifyUploadedObjectAndActivateTag(userId, validKey));

        when(s3.headObject(any(HeadObjectRequest.class)))
                .thenReturn(HeadObjectResponse.builder().contentType("image/webp").contentLength(600_000L).build());
        assertFalse(adapter.verifyUploadedObjectAndActivateTag(userId, validKey));

        when(s3.headObject(any(HeadObjectRequest.class)))
                .thenReturn(HeadObjectResponse.builder().contentType("image/webp").contentLength(120_000L).build());
        assertTrue(adapter.verifyUploadedObjectAndActivateTag(userId, validKey));
        verify(s3).putObjectTagging(any(PutObjectTaggingRequest.class));
    }
}
