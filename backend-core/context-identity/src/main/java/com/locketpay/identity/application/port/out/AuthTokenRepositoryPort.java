package com.locketpay.identity.application.port.out;

import com.locketpay.identity.domain.model.AuthToken;
import com.locketpay.identity.domain.model.AuthTokenType;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface AuthTokenRepositoryPort {
    Optional<AuthToken> findByTokenHash(String tokenHash, AuthTokenType type);
    Optional<AuthToken> findByTokenHashForUpdate(String tokenHash, AuthTokenType type);
    void invalidateUnusedTokens(UUID userId, AuthTokenType type, Instant usedAt);
    void invalidateAllUnusedTokens(UUID userId, Instant usedAt);
    AuthToken save(AuthToken token);
}
