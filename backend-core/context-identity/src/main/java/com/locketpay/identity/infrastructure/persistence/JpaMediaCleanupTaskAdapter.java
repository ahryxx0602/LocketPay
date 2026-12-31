package com.locketpay.identity.infrastructure.persistence;

import com.locketpay.identity.application.port.out.MediaCleanupTaskPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JpaMediaCleanupTaskAdapter implements MediaCleanupTaskPort {

    private final JdbcTemplate jdbcTemplate;

    public JpaMediaCleanupTaskAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void enqueueAvatarDeletion(String objectKey, String reason) {
        if (objectKey == null || objectKey.isBlank()) {
            return;
        }
        jdbcTemplate.update(
                """
                INSERT INTO s3_media_cleanup_tasks (id, bucket_type, object_key, reason, status, delete_after, created_at, updated_at)
                VALUES (gen_random_uuid(), 'AVATARS', ?, ?, 'PENDING', NOW(), NOW(), NOW())
                ON CONFLICT (bucket_type, object_key) WHERE status = 'PENDING' DO NOTHING
                """,
                objectKey, reason
        );
    }
}
