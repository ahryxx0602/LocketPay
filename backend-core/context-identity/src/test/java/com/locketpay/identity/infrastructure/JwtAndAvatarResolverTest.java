package com.locketpay.identity.infrastructure;

import com.locketpay.identity.application.port.out.JwtProviderPort;
import com.locketpay.identity.domain.model.SystemRole;
import com.locketpay.identity.infrastructure.s3.S3AvatarUrlResolverAdapter;
import com.locketpay.identity.infrastructure.security.JwtProviderAdapter;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.net.URI;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class JwtAndAvatarResolverTest {

    @Test
    void jwtProvider_generatesAndParsesValidToken_rejectsTamperedToken() {
        JwtProviderAdapter jwt = new JwtProviderAdapter("test-secret-key-with-at-least-32-bytes-length", 900);
        UUID userId = UUID.randomUUID();
        String token = jwt.generateAccessToken(userId, 3, SystemRole.USER);

        Optional<JwtProviderPort.JwtClaims> parsed = jwt.parseAndValidate(token);
        assertTrue(parsed.isPresent());
        assertEquals(userId, parsed.get().userId());
        assertEquals(3, parsed.get().tokenVersion());
        assertEquals(SystemRole.USER, parsed.get().systemRole());

        assertTrue(jwt.parseAndValidate(token + "tamper").isEmpty());
    }

    @Test
    void avatarUrlResolver_presignsWhenAvatarKeyPresent_returnsOAuthUrlOtherwise() throws Exception {
        S3Presigner presigner = mock(S3Presigner.class);
        PresignedGetObjectRequest presigned = mock(PresignedGetObjectRequest.class);
        when(presigned.url()).thenReturn(URI.create("https://s3.ap-south-1.amazonaws.com/bucket/avatars/u/k.webp?X-Amz-Signature=abc").toURL());
        when(presigner.presignGetObject(any(GetObjectPresignRequest.class))).thenReturn(presigned);

        S3AvatarUrlResolverAdapter resolver = new S3AvatarUrlResolverAdapter(presigner, "avatars-bucket", 60);

        String resolved = resolver.resolve("avatars/u/k.webp", null);
        assertTrue(resolved.contains("X-Amz-Signature=abc"));

        ArgumentCaptor<GetObjectPresignRequest> captor = ArgumentCaptor.forClass(GetObjectPresignRequest.class);
        verify(presigner).presignGetObject(captor.capture());
        assertEquals(Duration.ofMinutes(60), captor.getValue().signatureDuration());

        assertEquals("https://lh3.googleusercontent.com/pic", resolver.resolve(null, "https://lh3.googleusercontent.com/pic"));
        assertNull(resolver.resolve(null, null));
        verifyNoInteractions(mock(S3Presigner.class));
    }
}
