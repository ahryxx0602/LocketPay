-- LocketPay V1 Core Schema: IAM, Outbox, S3 Media Cleanup, System Configs & Tombstones
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL,
    email_verified_at TIMESTAMPTZ NULL,
    password_hash VARCHAR(255) NULL,
    auth_provider VARCHAR(20) NOT NULL CHECK (auth_provider IN ('LOCAL', 'GOOGLE')),
    google_sub VARCHAR(255) NULL,
    display_name VARCHAR(100) NOT NULL CHECK (CHAR_LENGTH(TRIM(display_name)) BETWEEN 1 AND 100),
    avatar_url TEXT NULL,
    avatar_key VARCHAR(255) NULL,
    system_role VARCHAR(20) NOT NULL DEFAULT 'USER' CHECK (system_role IN ('USER', 'SYSTEM_ADMIN')),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'SUSPENDED')),
    tier2_multimodal_consent_at TIMESTAMPTZ NULL,
    token_version INTEGER NOT NULL DEFAULT 1 CHECK (token_version >= 1),
    deleted_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_users_auth_consistency CHECK (
        deleted_at IS NOT NULL
        OR (auth_provider = 'LOCAL' AND password_hash IS NOT NULL AND google_sub IS NULL)
        OR (auth_provider = 'GOOGLE' AND google_sub IS NOT NULL AND password_hash IS NULL)
    ),
    CONSTRAINT chk_users_deleted_pii_cleared CHECK (
        deleted_at IS NULL
        OR (
            password_hash IS NULL
            AND google_sub IS NULL
            AND avatar_url IS NULL
            AND avatar_key IS NULL
            AND tier2_multimodal_consent_at IS NULL
        )
    ),
    CONSTRAINT chk_users_avatar_consistency CHECK (
        (avatar_key IS NULL OR avatar_url IS NULL)
        AND (
            avatar_key IS NULL
            OR avatar_key ~ '^avatars/[0-9a-f-]{36}/[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}\.webp$'
        )
    )
);

CREATE UNIQUE INDEX idx_users_email_lower ON users (LOWER(email)) WHERE deleted_at IS NULL;
CREATE UNIQUE INDEX idx_users_google_sub ON users (google_sub) WHERE deleted_at IS NULL AND google_sub IS NOT NULL;

CREATE TABLE auth_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_type VARCHAR(24) NOT NULL CHECK (token_type IN ('EMAIL_VERIFY', 'PASSWORD_RESET')),
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    used_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_auth_tokens_active ON auth_tokens (user_id, token_type) WHERE used_at IS NULL;

CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    family_id UUID NOT NULL,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'ROTATED', 'REVOKED')),
    replaced_by UUID NULL,
    rotated_at TIMESTAMPTZ NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_refresh_user_status ON refresh_tokens (user_id, status);
CREATE INDEX idx_refresh_family_status ON refresh_tokens (family_id, status);

CREATE TABLE user_devices (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    fcm_token VARCHAR(512) NOT NULL UNIQUE,
    platform VARCHAR(16) NOT NULL CHECK (platform IN ('IOS', 'ANDROID')),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_user_devices_user_active ON user_devices (user_id, is_active);

CREATE TABLE outbox_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    aggregate_type VARCHAR(64) NOT NULL,
    aggregate_id UUID NOT NULL,
    event_type VARCHAR(64) NOT NULL,
    payload JSONB NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'PROCESSING', 'PUBLISHED', 'FAILED', 'CANCELLED')),
    retry_count INTEGER NOT NULL DEFAULT 0 CHECK (retry_count >= 0),
    attempt_number INTEGER NOT NULL DEFAULT 0 CHECK (attempt_number >= 0),
    worker_id VARCHAR(128) NULL,
    lease_expires_at TIMESTAMPTZ NULL,
    next_retry_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    last_error_code VARCHAR(64) NULL,
    last_error_summary VARCHAR(500) NULL,
    failed_at TIMESTAMPTZ NULL,
    published_at TIMESTAMPTZ NULL,
    cancelled_at TIMESTAMPTZ NULL,
    cancelled_by UUID NULL,
    cancel_reason TEXT NULL,
    purge_after TIMESTAMPTZ NULL,
    fcm_targets_initialized_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_outbox_pending ON outbox_events (next_retry_at, created_at) WHERE status = 'PENDING';
CREATE INDEX idx_outbox_evt01_priority ON outbox_events (next_retry_at, created_at) WHERE status = 'PENDING' AND event_type = 'UserSessionRevokedEvent';
CREATE INDEX idx_outbox_processing_lease ON outbox_events (lease_expires_at) WHERE status = 'PROCESSING';
CREATE INDEX idx_outbox_failed ON outbox_events (created_at DESC) WHERE status = 'FAILED';
CREATE INDEX idx_outbox_purge_due ON outbox_events (purge_after) WHERE status IN ('PUBLISHED', 'CANCELLED');

CREATE TABLE s3_media_cleanup_tasks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    bucket_type VARCHAR(32) NOT NULL DEFAULT 'AVATARS' CHECK (bucket_type IN ('AVATARS')),
    object_key VARCHAR(255) NOT NULL CHECK (object_key ~ '^avatars/[0-9a-f-]{36}/[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}\.webp$'),
    reason VARCHAR(32) NOT NULL CHECK (reason IN ('AVATAR_REPLACED', 'AVATAR_REMOVED', 'ACCOUNT_DELETED')),
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'DELETED', 'FAILED')),
    retry_count INTEGER NOT NULL DEFAULT 0 CHECK (retry_count >= 0),
    last_error_code VARCHAR(64) NULL,
    delete_after TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_s3_media_cleanup_due ON s3_media_cleanup_tasks (delete_after) WHERE status IN ('PENDING', 'FAILED');
CREATE UNIQUE INDEX uq_s3_media_cleanup_pending ON s3_media_cleanup_tasks (bucket_type, object_key) WHERE status = 'PENDING';

CREATE TABLE system_configs (
    config_key VARCHAR(64) PRIMARY KEY,
    config_value VARCHAR(255) NOT NULL,
    version BIGINT NOT NULL DEFAULT 1,
    updated_by UUID NULL REFERENCES users(id),
    reason TEXT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO system_configs (config_key, config_value, version, reason)
VALUES ('tier2_multimodal_enabled', 'true', 1, 'Initial bootstrap')
ON CONFLICT (config_key) DO NOTHING;
