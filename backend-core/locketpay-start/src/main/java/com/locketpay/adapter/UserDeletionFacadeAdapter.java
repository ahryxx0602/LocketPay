package com.locketpay.adapter;

import com.locketpay.identity.application.port.out.AuthTokenRepositoryPort;
import com.locketpay.identity.application.port.out.MediaCleanupTaskPort;
import com.locketpay.identity.application.port.out.OutboxEventPort;
import com.locketpay.identity.application.port.out.RefreshTokenRepositoryPort;
import com.locketpay.identity.application.port.out.TokenVersionCachePort;
import com.locketpay.identity.application.port.out.UserAccountDeletionPort;
import com.locketpay.identity.application.port.out.UserDeviceRepositoryPort;
import com.locketpay.identity.application.port.out.UserRepositoryPort;
import com.locketpay.identity.domain.model.SystemRole;
import com.locketpay.identity.domain.model.User;
import com.locketpay.shared.error.ErrorCode;
import com.locketpay.shared.error.LocketPayException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.UUID;

/**
 * Cross-context account deletion facade (ADR-01 / ADR-02).
 * Currently handles identity + S3 avatar cleanup + Outbox events; will lock groups -> expenses -> financial
 * tables in ascending ID order as those Bounded Contexts are implemented.
 */
@Component
public class UserDeletionFacadeAdapter implements UserAccountDeletionPort {

    private final UserRepositoryPort userRepo;
    private final AuthTokenRepositoryPort authTokenRepo;
    private final RefreshTokenRepositoryPort refreshTokenRepo;
    private final UserDeviceRepositoryPort deviceRepo;
    private final MediaCleanupTaskPort mediaCleanup;
    private final OutboxEventPort outboxPort;
    private final TokenVersionCachePort tokenVersionCache;

    public UserDeletionFacadeAdapter(
            UserRepositoryPort userRepo,
            AuthTokenRepositoryPort authTokenRepo,
            RefreshTokenRepositoryPort refreshTokenRepo,
            UserDeviceRepositoryPort deviceRepo,
            MediaCleanupTaskPort mediaCleanup,
            OutboxEventPort outboxPort,
            TokenVersionCachePort tokenVersionCache
    ) {
        this.userRepo = userRepo;
        this.authTokenRepo = authTokenRepo;
        this.refreshTokenRepo = refreshTokenRepo;
        this.deviceRepo = deviceRepo;
        this.mediaCleanup = mediaCleanup;
        this.outboxPort = outboxPort;
        this.tokenVersionCache = tokenVersionCache;
    }

    @Override
    @Transactional
    public void deleteAccountCascade(UUID userId) {
        Instant now = Instant.now();
        User user = userRepo.findByIdForUpdate(userId)
                .filter(User::isActive)
                .orElseThrow(() -> new LocketPayException(ErrorCode.AUTH_UNAUTHORIZED));

        if (user.getSystemRole() == SystemRole.SYSTEM_ADMIN) {
            throw new LocketPayException(ErrorCode.CANNOT_DELETE_SYSTEM_ADMIN);
        }

        String oldAvatarKey = user.markDeleted(now);
        userRepo.save(user);

        authTokenRepo.invalidateAllUnusedTokens(userId, now);
        refreshTokenRepo.revokeAllByUserId(userId);
        deviceRepo.deactivateAllByUserId(userId);
        if (oldAvatarKey != null) {
            mediaCleanup.enqueueAvatarDeletion(oldAvatarKey, "ACCOUNT_DELETED");
        }

        outboxPort.publishSessionRevoked(userId, user.getTokenVersion(), "ACCOUNT_DELETED");
        outboxPort.publishAccountDeleted(userId, "ACCOUNT_PURGE");

        int newTokenVersion = user.getTokenVersion();
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    tokenVersionCache.updateMonotonic(userId, newTokenVersion);
                }
            });
        } else {
            tokenVersionCache.updateMonotonic(userId, newTokenVersion);
        }
    }
}
