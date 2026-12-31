package com.locketpay;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.locketpay.identity.application.port.out.AvatarStoragePort;
import com.locketpay.identity.application.port.out.AvatarUrlResolverPort;
import com.locketpay.identity.application.port.out.EmailSenderPort;
import com.locketpay.identity.application.port.out.GoogleTokenVerifierPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @MockitoBean
    private EmailSenderPort emailSender;

    @MockitoBean
    private GoogleTokenVerifierPort googleVerifier;

    @MockitoBean
    private AvatarStoragePort avatarStorage;

    @MockitoBean
    private AvatarUrlResolverPort avatarUrlResolver;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.execute("TRUNCATE TABLE s3_media_cleanup_tasks, outbox_events, user_devices, refresh_tokens, auth_tokens, users CASCADE");
        Set<String> keys = redisTemplate.keys("rl:*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
        Set<String> tvKeys = redisTemplate.keys("auth:tv:*");
        if (tvKeys != null && !tvKeys.isEmpty()) {
            redisTemplate.delete(tvKeys);
        }
    }

    @Test
    void fullAuthLifecycle_registerVerifyLoginRefreshReuseAndDeleteAccount() throws Exception {
        // 1. Register (no JWT issued)
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"test.user@example.com","password":"sample_dev_password","displayName":"Test User"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("test.user@example.com"))
                .andExpect(jsonPath("$.data.accessToken").doesNotExist());

        ArgumentCaptor<String> tokenCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailSender).sendVerificationEmail(eq("test.user@example.com"), eq("Test User"), tokenCaptor.capture());
        String verifyToken = tokenCaptor.getValue();

        // 2. Login before email verify -> 403 AUTH_EMAIL_NOT_VERIFIED
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"test.user@example.com","password":"sample_dev_password"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("AUTH_EMAIL_NOT_VERIFIED"));

        // 3. Verify email -> 200; replay -> 400 AUTH_ACTION_TOKEN_INVALID
        mockMvc.perform(post("/api/v1/auth/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("token", verifyToken))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.emailVerifiedAt").exists());

        mockMvc.perform(post("/api/v1/auth/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("token", verifyToken))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("AUTH_ACTION_TOKEN_INVALID"));

        // 4. Login -> 200 + tokens
        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"test.user@example.com","password":"sample_dev_password"}
                                """))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode loginData = objectMapper.readTree(loginResult.getResponse().getContentAsString()).get("data");
        String accessToken = loginData.get("accessToken").asText();
        String refreshToken1 = loginData.get("refreshToken").asText();
        String userId = loginData.get("user").get("id").asText();

        // 5. Refresh rotation
        MvcResult refreshResult = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("refreshToken", refreshToken1))))
                .andExpect(status().isOk())
                .andReturn();
        String accessToken2 = objectMapper.readTree(refreshResult.getResponse().getContentAsString())
                .get("data").get("accessToken").asText();

        // 6. Reuse rotated refresh token -> 401 AUTH_TOKEN_REUSE_DETECTED & commits token_version bump
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("refreshToken", refreshToken1))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("AUTH_TOKEN_REUSE_DETECTED"));

        // Access token from before reuse must now fail JwtFilter (token_version incremented in DB)
        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + accessToken2))
                .andExpect(status().isUnauthorized());

        // 7. Re-login and test Hybrid Avatar + Delete Account
        MvcResult relogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"test.user@example.com","password":"sample_dev_password"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String freshAccess = objectMapper.readTree(relogin.getResponse().getContentAsString())
                .get("data").get("accessToken").asText();

        String avatarKey = "avatars/" + userId + "/11111111-1111-4111-8111-111111111111.webp";
        when(avatarStorage.createPresignedUpload(any(), eq("image/webp"), anyLong()))
                .thenReturn(new AvatarStoragePort.PresignedPostPolicy("https://s3.example/post", Map.of("key", avatarKey), avatarKey, Instant.now().plusSeconds(90)));
        when(avatarStorage.verifyUploadedObjectAndActivateTag(UUID.fromString(userId), avatarKey)).thenReturn(true);
        when(avatarUrlResolver.resolve(eq(avatarKey), any())).thenReturn("https://s3.example/presigned-get");

        mockMvc.perform(post("/api/v1/users/me/avatar/presigned-upload")
                        .header("Authorization", "Bearer " + freshAccess)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"contentType":"image/webp","contentLength":102400}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.avatarKey").value(avatarKey));

        mockMvc.perform(patch("/api/v1/users/me")
                        .header("Authorization", "Bearer " + freshAccess)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("avatarKey", avatarKey, "acceptTier2Consent", true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.avatarUrl").value("https://s3.example/presigned-get"));

        String dbAvatarUrl = jdbcTemplate.queryForObject("SELECT avatar_url FROM users WHERE id = ?", String.class, UUID.fromString(userId));
        assertNull(dbAvatarUrl);

        // 8. Delete Account -> 204 & enqueues avatar cleanup
        mockMvc.perform(delete("/api/v1/users/me")
                        .header("Authorization", "Bearer " + freshAccess))
                .andExpect(status().isNoContent());

        Integer queuedCleanup = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM s3_media_cleanup_tasks WHERE object_key = ? AND reason = 'ACCOUNT_DELETED'",
                Integer.class, avatarKey
        );
        assertEquals(1, queuedCleanup);
    }

    @Test
    void googleTakeover_unverifiedLocalUser_revokesOldTokensAndSwitchesProvider() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"takeover@example.com","password":"sample_dev_password","displayName":"Local"}
                                """))
                .andExpect(status().isCreated());

        when(googleVerifier.verify(eq("valid-google-token"), any()))
                .thenReturn(Optional.of(new GoogleTokenVerifierPort.GoogleUserInfo(
                        "google-sub-123", "takeover@example.com", "Google Name", "https://lh3.googleusercontent.com/pic"
                )));
        when(avatarUrlResolver.resolve(any(), eq("https://lh3.googleusercontent.com/pic")))
                .thenReturn("https://lh3.googleusercontent.com/pic");

        mockMvc.perform(post("/api/v1/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idToken":"valid-google-token"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.user.authProvider").value("GOOGLE"))
                .andExpect(jsonPath("$.data.user.avatarUrl").value("https://lh3.googleusercontent.com/pic"));

        String provider = jdbcTemplate.queryForObject("SELECT auth_provider FROM users WHERE google_sub = 'google-sub-123'", String.class);
        assertEquals("GOOGLE", provider);
    }

    @Test
    void logoutDeviceSuspendedResetPasswordPatchNullAndRateLimit_workAsSpecified() throws Exception {
        // Register & verify
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"ops@example.com","password":"sample_dev_password","displayName":"Ops User"}
                                """))
                .andExpect(status().isCreated());

        ArgumentCaptor<String> verifyCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailSender).sendVerificationEmail(eq("ops@example.com"), eq("Ops User"), verifyCaptor.capture());

        mockMvc.perform(post("/api/v1/auth/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("token", verifyCaptor.getValue()))))
                .andExpect(status().isOk());

        MvcResult loginRes = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"ops@example.com","password":"sample_dev_password"}
                                """))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode loginData = objectMapper.readTree(loginRes.getResponse().getContentAsString()).get("data");
        String access = loginData.get("accessToken").asText();
        String refresh = loginData.get("refreshToken").asText();
        String userId = loginData.get("user").get("id").asText();

        // Upsert FCM device & Logout (200 OK + deactivates device + revokes refresh token)
        mockMvc.perform(put("/api/v1/users/me/devices")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fcmToken":"fcm-dev-1","platform":"IOS"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isActive").value(true));

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("refreshToken", refresh, "fcmToken", "fcm-dev-1"))))
                .andExpect(status().isOk());

        Boolean deviceActive = jdbcTemplate.queryForObject("SELECT is_active FROM user_devices WHERE fcm_token = 'fcm-dev-1'", Boolean.class);
        assertFalse(Boolean.TRUE.equals(deviceActive));

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("refreshToken", refresh))))
                .andExpect(status().isUnauthorized());

        // PATCH omitted avatarUrl vs explicit null avatarUrl
        String avatarKey = "avatars/" + userId + "/33333333-3333-4333-8333-333333333333.webp";
        when(avatarStorage.verifyUploadedObjectAndActivateTag(UUID.fromString(userId), avatarKey)).thenReturn(true);
        when(avatarUrlResolver.resolve(eq(avatarKey), any())).thenReturn("https://s3.example/avatar");

        mockMvc.perform(patch("/api/v1/users/me")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("avatarKey", avatarKey))))
                .andExpect(status().isOk());

        // Omitting avatarUrl preserves avatarKey
        mockMvc.perform(patch("/api/v1/users/me")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Ops Updated"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.displayName").value("Ops Updated"));

        String persistedKey = jdbcTemplate.queryForObject("SELECT avatar_key FROM users WHERE id = ?", String.class, UUID.fromString(userId));
        assertEquals(avatarKey, persistedKey);

        // Explicit null removes avatar and enqueues AVATAR_REMOVED
        mockMvc.perform(patch("/api/v1/users/me")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"avatarUrl\":null}"))
                .andExpect(status().isOk());

        Integer removedCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM s3_media_cleanup_tasks WHERE object_key = ? AND reason = 'AVATAR_REMOVED'",
                Integer.class, avatarKey
        );
        assertEquals(1, removedCount);

        // Forgot & Reset Password revokes old access tokens
        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"ops@example.com"}
                                """))
                .andExpect(status().isOk());

        ArgumentCaptor<String> resetCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailSender).sendPasswordResetEmail(eq("ops@example.com"), eq("Ops Updated"), resetCaptor.capture());

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("token", resetCaptor.getValue(), "newPassword", "new_sample_password"))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + access))
                .andExpect(status().isUnauthorized());

        // Suspended account blocked on login
        jdbcTemplate.update("UPDATE users SET status = 'SUSPENDED' WHERE id = ?", UUID.fromString(userId));
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"ops@example.com","password":"new_sample_password"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("AUTH_ACCOUNT_SUSPENDED"));

        // Rate limit on repeated login (> 5/60s) using isolated IP
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/v1/auth/login")
                            .with(req -> {
                                req.setRemoteAddr("10.0.0.99");
                                return req;
                            })
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"email":"ops@example.com","password":"wrong"}
                                    """))
                    .andExpect(status().isUnauthorized());
        }
        mockMvc.perform(post("/api/v1/auth/login")
                        .with(req -> {
                            req.setRemoteAddr("10.0.0.99");
                            return req;
                        })
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"ops@example.com","password":"wrong"}
                                """))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.errorCode").value("RATE_LIMITED"));
    }
}
