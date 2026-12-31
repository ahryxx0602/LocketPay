package com.locketpay.identity.application.port.out;

import java.util.UUID;

public interface OutboxEventPort {
    void publishSessionRevoked(UUID userId, int newTokenVersion, String reason);
    void publishAccountDeleted(UUID userId, String deletionScope);
}
