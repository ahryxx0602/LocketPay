package com.locketpay.identity.application.service;

import com.locketpay.identity.application.port.out.AvatarStoragePort;
import com.locketpay.identity.application.port.out.AvatarUrlResolverPort;
import com.locketpay.identity.application.port.out.MediaCleanupTaskPort;
import com.locketpay.identity.application.port.out.RateLimitPort;
import com.locketpay.identity.application.port.out.UserAccountDeletionPort;
import com.locketpay.identity.application.port.out.UserDeviceRepositoryPort;
import com.locketpay.identity.application.port.out.UserRepositoryPort;
import com.locketpay.identity.domain.model.SystemRole;
import com.locketpay.identity.domain.model.User;
import com.locketpay.identity.presentation.dto.AuthDtos;
import com.locketpay.identity.presentation.dto.UserProfileDtos;
import com.locketpay.shared.error.ErrorCode;
import com.locketpay.shared.error.LocketPayException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserProfileService {

    private final UserRepositoryPort userRepo;
    private final UserDeviceRepositoryPort deviceRepo;
    private final AvatarStoragePort avatarStorage;
    private final AvatarUrlResolverPort avatarUrlResolver;
    private final MediaCleanupTaskPort mediaCleanup;
    private final RateLimitPort rateLimit;
    private final UserAccountDeletionPort accountDeletionPort;
    private final TransactionTemplate transactionTemplate;
    private final Set<String> allowedOAuthAvatarHosts;

    public UserProfileService(
            UserRepositoryPort userRepo,
            UserDeviceRepositoryPort deviceRepo,
            AvatarStoragePort avatarStorage,
            AvatarUrlResolverPort avatarUrlResolver,
            MediaCleanupTaskPort mediaCleanup,
            RateLimitPort rateLimit,
            UserAccountDeletionPort accountDeletionPort,
            TransactionTemplate transactionTemplate,
            @Value("${locketpay.auth.avatar-oauth-allowed-hosts:lh3.googleusercontent.com}") String allowedHostsRaw
    ) {
        this.userRepo = userRepo;
        this.deviceRepo = deviceRepo;
        this.avatarStorage = avatarStorage;
        this.avatarUrlResolver = avatarUrlResolver;
        this.mediaCleanup = mediaCleanup;
        this.rateLimit = rateLimit;
        this.accountDeletionPort = accountDeletionPort;
        this.transactionTemplate = transactionTemplate;
        this.allowedOAuthAvatarHosts = Arrays.stream(allowedHostsRaw.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .collect(Collectors.toUnmodifiableSet());
    }

    @Transactional(readOnly = true)
    public AuthDtos.UserSummaryDto getProfile(UUID userId) {
        User user = userRepo.findById(userId)
                .filter(User::isActive)
                .orElseThrow(() -> new LocketPayException(ErrorCode.AUTH_UNAUTHORIZED));
        String resolvedUrl = avatarUrlResolver.resolve(user.getAvatarKey(), user.getAvatarUrl());
        return AuthDtos.UserSummaryDto.from(user, resolvedUrl);
    }

    public UserProfileDtos.AvatarPresignedUploadResponse createAvatarPresignedUpload(
            UUID userId,
            UserProfileDtos.AvatarPresignedUploadRequest req
    ) {
        if (!rateLimit.allow("rl:s3:presign:" + userId, 20, Duration.ofSeconds(60))) {
            throw new LocketPayException(ErrorCode.RATE_LIMITED);
        }
        if (!"image/webp".equalsIgnoreCase(req.contentType()) || req.contentLength() < 1 || req.contentLength() > 524_288L) {
            throw new LocketPayException(ErrorCode.VALIDATION_ERROR, "Avatar bắt buộc image/webp và kích thước 1..524288 bytes");
        }
        AvatarStoragePort.PresignedPostPolicy policy = avatarStorage.createPresignedUpload(
                userId, req.contentType(), req.contentLength()
        );
        return new UserProfileDtos.AvatarPresignedUploadResponse(
                policy.uploadUrl(), policy.fields(), policy.avatarKey(), policy.expiresAt()
        );
    }

    public AuthDtos.UserSummaryDto updateProfile(UUID userId, UserProfileDtos.UpdateProfileRequest req) {
        if (req.getDisplayName() != null && !StringUtils.hasText(req.getDisplayName())) {
            throw new LocketPayException(ErrorCode.VALIDATION_ERROR, "displayName không được để trống");
        }

        String verifiedAvatarKey = null;
        if (StringUtils.hasText(req.getAvatarKey())) {
            verifiedAvatarKey = req.getAvatarKey().trim();
            // Verify S3 HeadObject + PutObjectTagging OUTSIDE DB transaction to avoid holding row lock over HTTP
            if (!avatarStorage.verifyUploadedObjectAndActivateTag(userId, verifiedAvatarKey)) {
                throw new LocketPayException(ErrorCode.INVALID_IMAGE_KEY);
            }
        } else if (req.isAvatarUrlProvided() && req.getAvatarUrl() != null) {
            validateOAuthAvatarUrl(req.getAvatarUrl());
        }

        final String finalAvatarKey = verifiedAvatarKey;
        User saved = transactionTemplate.execute(status -> {
            User user = userRepo.findByIdForUpdate(userId)
                    .filter(User::isActive)
                    .orElseThrow(() -> new LocketPayException(ErrorCode.AUTH_UNAUTHORIZED));

            Instant now = Instant.now();
            if (req.getDisplayName() != null) {
                user.updateDisplayName(req.getDisplayName(), now);
            }

            if (finalAvatarKey != null) {
                String oldKey = user.updateUploadedAvatarKey(finalAvatarKey, now);
                if (oldKey != null) {
                    mediaCleanup.enqueueAvatarDeletion(oldKey, "AVATAR_REPLACED");
                }
            } else if (req.isAvatarUrlProvided()) {
                String rawUrl = req.getAvatarUrl();
                String oldKey = user.updateOAuthAvatarUrl(rawUrl, now);
                if (oldKey != null) {
                    mediaCleanup.enqueueAvatarDeletion(oldKey, rawUrl == null ? "AVATAR_REMOVED" : "AVATAR_REPLACED");
                }
            }

            if (req.getAcceptTier2Consent() != null) {
                user.updateTier2Consent(req.getAcceptTier2Consent(), now);
            }

            return userRepo.save(user);
        });

        String resolvedUrl = avatarUrlResolver.resolve(saved.getAvatarKey(), saved.getAvatarUrl());
        return AuthDtos.UserSummaryDto.from(saved, resolvedUrl);
    }

    @Transactional
    public UserProfileDtos.DeviceResponse upsertDevice(UUID userId, UserProfileDtos.UpsertDeviceRequest req) {
        deviceRepo.upsertDevice(userId, req.fcmToken().trim(), req.platform());
        return new UserProfileDtos.DeviceResponse(req.platform(), true);
    }

    public void deleteAccount(UUID userId) {
        User user = userRepo.findById(userId)
                .filter(User::isActive)
                .orElseThrow(() -> new LocketPayException(ErrorCode.AUTH_UNAUTHORIZED));
        if (user.getSystemRole() == SystemRole.SYSTEM_ADMIN) {
            throw new LocketPayException(ErrorCode.CANNOT_DELETE_SYSTEM_ADMIN);
        }
        accountDeletionPort.deleteAccountCascade(userId);
    }

    private void validateOAuthAvatarUrl(String rawUrl) {
        try {
            URI uri = URI.create(rawUrl);
            if (!"https".equalsIgnoreCase(uri.getScheme())
                    || uri.getHost() == null
                    || !allowedOAuthAvatarHosts.contains(uri.getHost().toLowerCase())) {
                throw new LocketPayException(ErrorCode.VALIDATION_ERROR, "avatarUrl không thuộc HTTPS allowlist");
            }
        } catch (IllegalArgumentException ex) {
            throw new LocketPayException(ErrorCode.VALIDATION_ERROR, "avatarUrl không hợp lệ");
        }
    }
}
