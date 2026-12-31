package com.locketpay.identity.application.port.out;

import java.util.Optional;
import java.util.UUID;

public interface TokenVersionCachePort {
    void updateMonotonic(UUID userId, int newTokenVersion);
    Optional<Integer> getTokenVersion(UUID userId);
}
