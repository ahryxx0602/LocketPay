package com.locketpay.identity.infrastructure.persistence;

import com.locketpay.identity.application.port.out.AuthTokenRepositoryPort;
import com.locketpay.identity.domain.model.AuthToken;
import com.locketpay.identity.domain.model.AuthTokenType;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaAuthTokenRepositoryAdapter implements AuthTokenRepositoryPort {

    private final SpringDataAuthTokenRepository repo;

    public JpaAuthTokenRepositoryAdapter(SpringDataAuthTokenRepository repo) {
        this.repo = repo;
    }

    @Override
    public Optional<AuthToken> findByTokenHash(String tokenHash, AuthTokenType type) {
        return repo.findByTokenHash(tokenHash, type).map(AuthTokenJpaEntity::toDomain);
    }

    @Override
    public Optional<AuthToken> findByTokenHashForUpdate(String tokenHash, AuthTokenType type) {
        return repo.findByTokenHashForUpdate(tokenHash, type).map(AuthTokenJpaEntity::toDomain);
    }

    @Override
    public void invalidateUnusedTokens(UUID userId, AuthTokenType type, Instant usedAt) {
        repo.invalidateUnusedTokens(userId, type, usedAt);
    }

    @Override
    public void invalidateAllUnusedTokens(UUID userId, Instant usedAt) {
        repo.invalidateAllUnusedTokens(userId, usedAt);
    }

    @Override
    public AuthToken save(AuthToken token) {
        return repo.save(AuthTokenJpaEntity.fromDomain(token)).toDomain();
    }
}
