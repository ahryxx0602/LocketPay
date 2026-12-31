package com.locketpay.identity.infrastructure.persistence;

import com.locketpay.identity.application.port.out.RefreshTokenRepositoryPort;
import com.locketpay.identity.domain.model.RefreshToken;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaRefreshTokenRepositoryAdapter implements RefreshTokenRepositoryPort {

    private final SpringDataRefreshTokenRepository repo;

    public JpaRefreshTokenRepositoryAdapter(SpringDataRefreshTokenRepository repo) {
        this.repo = repo;
    }

    @Override
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return repo.findByTokenHash(tokenHash).map(RefreshTokenJpaEntity::toDomain);
    }

    @Override
    public Optional<RefreshToken> findByTokenHashForUpdate(String tokenHash) {
        return repo.findByTokenHashForUpdate(tokenHash).map(RefreshTokenJpaEntity::toDomain);
    }

    @Override
    public void revokeFamily(UUID familyId) {
        repo.revokeFamily(familyId);
    }

    @Override
    public void revokeAllByUserId(UUID userId) {
        repo.revokeAllByUserId(userId);
    }

    @Override
    public RefreshToken save(RefreshToken token) {
        return repo.save(RefreshTokenJpaEntity.fromDomain(token)).toDomain();
    }
}
