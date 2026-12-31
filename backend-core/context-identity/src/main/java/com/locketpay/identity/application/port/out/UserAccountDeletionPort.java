package com.locketpay.identity.application.port.out;

import java.util.UUID;

/**
 * Cross-context deletion coordinator port implemented in locketpay-start/adapter/ (ADR-01).
 */
public interface UserAccountDeletionPort {
    void deleteAccountCascade(UUID userId);
}
