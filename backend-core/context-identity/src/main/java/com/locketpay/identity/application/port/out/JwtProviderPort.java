package com.locketpay.identity.application.port.out;

import com.locketpay.identity.domain.model.SystemRole;

import java.util.Optional;
import java.util.UUID;

public interface JwtProviderPort {
    record JwtClaims(UUID userId, int tokenVersion, SystemRole systemRole) {}

    String generateAccessToken(UUID userId, int tokenVersion, SystemRole systemRole);
    Optional<JwtClaims> parseAndValidate(String token);
}
