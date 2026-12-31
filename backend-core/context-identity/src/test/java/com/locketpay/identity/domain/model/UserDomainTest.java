package com.locketpay.identity.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserDomainTest {

    @Test
    void registerLocal_normalizesEmailAndEnforcesInvariants() {
        Instant now = Instant.now();
        User user = User.registerLocal("  Minh.Anh@Example.COM ", "$2a$10$hash", "  Minh Anh ", now);

        assertEquals("minh.anh@example.com", user.getEmail());
        assertEquals("Minh Anh", user.getDisplayName());
        assertEquals(AuthProvider.LOCAL, user.getAuthProvider());
        assertEquals(1, user.getTokenVersion());
        assertTrue(user.isActive());
    }

    @Test
    void avatarUpdates_enforceMutualExclusionAndReturnOldKey() {
        Instant now = Instant.now();
        User user = User.registerGoogle("u@example.com", "sub-1", "User", "https://lh3.googleusercontent.com/a", now);
        String key1 = "avatars/" + user.getId() + "/11111111-1111-4111-8111-111111111111.webp";
        String key2 = "avatars/" + user.getId() + "/22222222-2222-4222-8222-222222222222.webp";

        assertNull(user.updateUploadedAvatarKey(key1, now));
        assertEquals(key1, user.getAvatarKey());
        assertNull(user.getAvatarUrl());

        assertEquals(key1, user.updateUploadedAvatarKey(key2, now));
        assertEquals(key2, user.getAvatarKey());
        assertNull(user.getAvatarUrl());

        assertEquals(key2, user.updateOAuthAvatarUrl(null, now));
        assertNull(user.getAvatarKey());
        assertNull(user.getAvatarUrl());
    }

    @Test
    void updateUploadedAvatarKey_rejectsInvalidFormat() {
        Instant now = Instant.now();
        User user = User.registerLocal("u@example.com", "hash", "User", now);
        assertThrows(IllegalArgumentException.class, () ->
                user.updateUploadedAvatarKey("receipts/" + user.getId() + "/bad.png", now));
    }

    @Test
    void markDeleted_anonymizesPiiAndBlocksSystemAdmin() {
        Instant now = Instant.now();
        User normal = User.registerLocal("u@example.com", "hash", "User", now);
        String key = "avatars/" + normal.getId() + "/11111111-1111-4111-8111-111111111111.webp";
        normal.updateUploadedAvatarKey(key, now);

        String oldKey = normal.markDeleted(now);
        assertEquals(key, oldKey);
        assertTrue(normal.isDeleted());
        assertNull(normal.getPasswordHash());
        assertNull(normal.getAvatarUrl());
        assertNull(normal.getAvatarKey());
        assertEquals(2, normal.getTokenVersion());

        User admin = new User(
                UUID.randomUUID(), "admin@locketpay.local", now, "hash", AuthProvider.LOCAL, null,
                "Admin", null, null, SystemRole.SYSTEM_ADMIN, AccountStatus.ACTIVE, null, 1, null, now, now
        );
        assertThrows(IllegalStateException.class, () -> admin.markDeleted(now));
    }
}
