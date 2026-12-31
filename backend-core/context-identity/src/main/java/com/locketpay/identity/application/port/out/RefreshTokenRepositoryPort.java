package com.locketpay.identity.application.port.out;

import com.locketpay.identity.domain.model.RefreshToken;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepositoryPort {
    Optional<RefreshToken> findByTokenHash(String tokenHash);
    Optional<RefreshToken> findByTokenHashForUpdate(String tokenHash);
    void revokeFamily(UUID familyId);
    void revokeAllByUserId(UUID userId);
    RefreshToken save(RefreshToken token);
}
