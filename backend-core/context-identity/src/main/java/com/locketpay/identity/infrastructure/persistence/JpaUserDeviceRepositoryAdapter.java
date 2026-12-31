package com.locketpay.identity.infrastructure.persistence;

import com.locketpay.identity.application.port.out.UserDeviceRepositoryPort;
import com.locketpay.identity.domain.model.DevicePlatform;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class JpaUserDeviceRepositoryAdapter implements UserDeviceRepositoryPort {

    private final JdbcTemplate jdbcTemplate;

    public JpaUserDeviceRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void upsertDevice(UUID userId, String fcmToken, DevicePlatform platform) {
        jdbcTemplate.update(
                """
                INSERT INTO user_devices (id, user_id, fcm_token, platform, is_active, created_at, updated_at)
                VALUES (gen_random_uuid(), ?, ?, ?, TRUE, NOW(), NOW())
                ON CONFLICT (fcm_token) DO UPDATE
                SET user_id = EXCLUDED.user_id,
                    platform = EXCLUDED.platform,
                    is_active = TRUE,
                    updated_at = NOW()
                """,
                userId, fcmToken, platform.name()
        );
    }

    @Override
    public void deactivateDevice(UUID userId, String fcmToken) {
        jdbcTemplate.update(
                "UPDATE user_devices SET is_active = FALSE, updated_at = NOW() WHERE user_id = ? AND fcm_token = ?",
                userId, fcmToken
        );
    }

    @Override
    public void deactivateAllByUserId(UUID userId) {
        jdbcTemplate.update(
                "UPDATE user_devices SET is_active = FALSE, updated_at = NOW() WHERE user_id = ? AND is_active = TRUE",
                userId
        );
    }
}
