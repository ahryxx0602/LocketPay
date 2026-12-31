package com.locketpay.identity.infrastructure.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.locketpay.identity.application.port.out.OutboxEventPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.UUID;

@Repository
public class JpaOutboxEventAdapter implements OutboxEventPort {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public JpaOutboxEventAdapter(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publishSessionRevoked(UUID userId, int newTokenVersion, String reason) {
        insertEvent(
                "USER",
                userId,
                "UserSessionRevokedEvent",
                Map.of(
                        "userId", userId.toString(),
                        "newTokenVersion", newTokenVersion,
                        "reason", reason
                )
        );
    }

    @Override
    public void publishAccountDeleted(UUID userId, String deletionScope) {
        insertEvent(
                "USER",
                userId,
                "AccountOrExpenseDeletedEvent",
                Map.of(
                        "userId", userId.toString(),
                        "deletionScope", deletionScope
                )
        );
    }

    private void insertEvent(String aggregateType, UUID aggregateId, String eventType, Map<String, Object> payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            jdbcTemplate.update(
                    """
                    INSERT INTO outbox_events (id, aggregate_type, aggregate_id, event_type, payload, status, next_retry_at, created_at, updated_at)
                    VALUES (gen_random_uuid(), ?, ?, ?, ?::jsonb, 'PENDING', NOW(), NOW(), NOW())
                    """,
                    aggregateType, aggregateId, eventType, json
            );
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize outbox payload", e);
        }
    }
}
