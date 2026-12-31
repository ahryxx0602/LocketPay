package com.locketpay.identity.application.service;

import com.locketpay.identity.application.exception.TokenReuseDetectedException;
import com.locketpay.identity.application.port.out.AuthTokenRepositoryPort;
import com.locketpay.identity.application.port.out.AvatarUrlResolverPort;
import com.locketpay.identity.application.port.out.EmailSenderPort;
import com.locketpay.identity.application.port.out.GoogleTokenVerifierPort;
import com.locketpay.identity.application.port.out.JwtProviderPort;
import com.locketpay.identity.application.port.out.OutboxEventPort;
import com.locketpay.identity.application.port.out.PasswordHasherPort;
import com.locketpay.identity.application.port.out.RateLimitPort;
import com.locketpay.identity.application.port.out.RefreshTokenRepositoryPort;
import com.locketpay.identity.application.port.out.TokenVersionCachePort;
import com.locketpay.identity.application.port.out.UserDeviceRepositoryPort;
import com.locketpay.identity.application.port.out.UserRepositoryPort;
import com.locketpay.identity.domain.model.AccountStatus;
import com.locketpay.identity.domain.model.AuthProvider;
import com.locketpay.identity.domain.model.AuthToken;
import com.locketpay.identity.domain.model.AuthTokenType;
import com.locketpay.identity.domain.model.RefreshToken;
import com.locketpay.identity.domain.model.User;
import com.locketpay.identity.presentation.dto.AuthDtos;
import com.locketpay.shared.error.ErrorCode;
import com.locketpay.shared.error.LocketPayException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    private static final Duration EMAIL_VERIFY_TTL = Duration.ofHours(24);
    private static final Duration PASSWORD_RESET_TTL = Duration.ofMinutes(15);

    private final UserRepositoryPort userRepo;
    private final AuthTokenRepositoryPort authTokenRepo;
    private final RefreshTokenRepositoryPort refreshTokenRepo;
    private final UserDeviceRepositoryPort deviceRepo;
    private final OutboxEventPort outboxPort;
    private final TokenVersionCachePort tokenVersionCache;
    private final RateLimitPort rateLimit;
    private final PasswordHasherPort passwordHasher;
    private final JwtProviderPort jwtProvider;
    private final EmailSenderPort emailSender;
    private final GoogleTokenVerifierPort googleVerifier;
    private final AvatarUrlResolverPort avatarUrlResolver;
    private final long refreshTtlSeconds;

    public AuthService(
            UserRepositoryPort userRepo,
            AuthTokenRepositoryPort authTokenRepo,
            RefreshTokenRepositoryPort refreshTokenRepo,
            UserDeviceRepositoryPort deviceRepo,
            OutboxEventPort outboxPort,
            TokenVersionCachePort tokenVersionCache,
            RateLimitPort rateLimit,
            PasswordHasherPort passwordHasher,
            JwtProviderPort jwtProvider,
            EmailSenderPort emailSender,
            GoogleTokenVerifierPort googleVerifier,
            AvatarUrlResolverPort avatarUrlResolver,
            @Value("${locketpay.jwt.refresh-ttl-seconds:2592000}") long refreshTtlSeconds
    ) {
        this.userRepo = userRepo;
        this.authTokenRepo = authTokenRepo;
        this.refreshTokenRepo = refreshTokenRepo;
        this.deviceRepo = deviceRepo;
        this.outboxPort = outboxPort;
        this.tokenVersionCache = tokenVersionCache;
        this.rateLimit = rateLimit;
        this.passwordHasher = passwordHasher;
        this.jwtProvider = jwtProvider;
        this.emailSender = emailSender;
        this.googleVerifier = googleVerifier;
        this.avatarUrlResolver = avatarUrlResolver;
        this.refreshTtlSeconds = refreshTtlSeconds;
    }

    @Transactional
    public AuthDtos.UserSummaryDto register(AuthDtos.RegisterRequest req, String clientIp) {
        enforceEndpointRateLimit(clientIp);
        validatePasswordLength(req.password());

        String email = User.normalizeEmail(req.email());
        if (userRepo.existsActiveByEmail(email)) {
            throw new LocketPayException(ErrorCode.AUTH_EMAIL_ALREADY_EXISTS);
        }

        Instant now = Instant.now();
        User saved = userRepo.save(User.registerLocal(email, passwordHasher.hash(req.password()), req.displayName(), now));
        String rawToken = issueAuthToken(saved.getId(), AuthTokenType.EMAIL_VERIFY, EMAIL_VERIFY_TTL, now);

        TokenSupport.afterCommit(() ->
                emailSender.sendVerificationEmail(saved.getEmail(), saved.getDisplayName(), rawToken)
        );
        return AuthDtos.UserSummaryDto.from(saved, null);
    }

    @Transactional
    public AuthDtos.AuthTokenResponse login(AuthDtos.LoginRequest req, String clientIp) {
        String email = User.normalizeEmail(req.email());
        String emailHash = TokenSupport.sha256Hex(email);
        if (!rateLimit.allow("rl:auth:login:" + clientIp + ":" + emailHash, 5, Duration.ofSeconds(60))) {
            throw new LocketPayException(ErrorCode.RATE_LIMITED);
        }

        User user = userRepo.findActiveByEmail(email)
                .orElseThrow(() -> new LocketPayException(ErrorCode.AUTH_INVALID_CREDENTIALS));

        if (user.getAuthProvider() != AuthProvider.LOCAL || !passwordHasher.matches(req.password(), user.getPasswordHash())) {
            throw new LocketPayException(ErrorCode.AUTH_INVALID_CREDENTIALS);
        }
        if (user.getStatus() == AccountStatus.SUSPENDED) {
            throw new LocketPayException(ErrorCode.AUTH_ACCOUNT_SUSPENDED);
        }
        if (!user.isEmailVerified()) {
            throw new LocketPayException(ErrorCode.AUTH_EMAIL_NOT_VERIFIED);
        }

        return issueSessionTokens(user, null, Instant.now());
    }

    @Transactional
    public AuthDtos.AuthTokenResponse googleLogin(AuthDtos.GoogleLoginRequest req, String clientIp) {
        enforceEndpointRateLimit(clientIp);

        GoogleTokenVerifierPort.GoogleUserInfo info = googleVerifier.verify(req.idToken(), req.nonce())
                .orElseThrow(() -> new LocketPayException(ErrorCode.AUTH_GOOGLE_TOKEN_INVALID));

        Instant now = Instant.now();
        String normalizedEmail = User.normalizeEmail(info.email());

        Optional<User> bySub = userRepo.findActiveByGoogleSub(info.sub());
        if (bySub.isPresent()) {
            User user = bySub.get();
            if (user.getStatus() == AccountStatus.SUSPENDED) {
                throw new LocketPayException(ErrorCode.AUTH_ACCOUNT_SUSPENDED);
            }
            return issueSessionTokens(user, null, now);
        }

        Optional<User> byEmail = userRepo.findActiveByEmailForUpdate(normalizedEmail);
        if (byEmail.isPresent()) {
            User existing = byEmail.get();
            if (existing.getStatus() == AccountStatus.SUSPENDED) {
                throw new LocketPayException(ErrorCode.AUTH_ACCOUNT_SUSPENDED);
            }
            if (existing.getAuthProvider() == AuthProvider.LOCAL) {
                existing.takeoverByGoogle(info.sub(), info.pictureUrl(), now);
                userRepo.save(existing);
                authTokenRepo.invalidateAllUnusedTokens(existing.getId(), now);
                refreshTokenRepo.revokeAllByUserId(existing.getId());
                deviceRepo.deactivateAllByUserId(existing.getId());
                revokeSessionWithOutbox(existing.getId(), existing.getTokenVersion(), "GOOGLE_TAKEOVER");
                return issueSessionTokens(existing, null, now);
            }
            throw new LocketPayException(ErrorCode.AUTH_GOOGLE_TOKEN_INVALID);
        }

        User created = userRepo.save(User.registerGoogle(normalizedEmail, info.sub(), info.displayName(), info.pictureUrl(), now));
        return issueSessionTokens(created, null, now);
    }

    @Transactional(noRollbackFor = TokenReuseDetectedException.class)
    public AuthDtos.AuthTokenResponse refresh(AuthDtos.RefreshRequest req, String clientIp) {
        enforceEndpointRateLimit(clientIp);
        Instant now = Instant.now();
        String tokenHash = TokenSupport.sha256Hex(req.refreshToken());

        // Unlocked read to obtain userId, then enforce lock order: users FOR UPDATE -> refresh_tokens FOR UPDATE (ADR-02 / ADR-05)
        RefreshToken unlocked = refreshTokenRepo.findByTokenHash(tokenHash)
                .orElseThrow(() -> new LocketPayException(ErrorCode.AUTH_REFRESH_TOKEN_EXPIRED));

        User user = userRepo.findByIdForUpdate(unlocked.getUserId())
                .orElseThrow(() -> new LocketPayException(ErrorCode.AUTH_REFRESH_TOKEN_EXPIRED));

        if (user.isDeleted()) {
            throw new LocketPayException(ErrorCode.AUTH_REFRESH_TOKEN_EXPIRED);
        }
        if (user.getStatus() == AccountStatus.SUSPENDED) {
            throw new LocketPayException(ErrorCode.AUTH_ACCOUNT_SUSPENDED);
        }

        RefreshToken current = refreshTokenRepo.findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() -> new LocketPayException(ErrorCode.AUTH_REFRESH_TOKEN_EXPIRED));

        if (current.isRotated()) {
            refreshTokenRepo.revokeFamily(current.getFamilyId());
            user.incrementTokenVersion(now);
            userRepo.save(user);
            revokeSessionWithOutbox(user.getId(), user.getTokenVersion(), "REFRESH_TOKEN_REUSE");
            throw new TokenReuseDetectedException();
        }
        if (!current.isActiveAt(now)) {
            throw new LocketPayException(ErrorCode.AUTH_REFRESH_TOKEN_EXPIRED);
        }

        current.markRotated();
        refreshTokenRepo.save(current);
        return issueSessionTokens(user, current.getFamilyId(), now);
    }

    @Transactional
    public void logout(UUID userId, AuthDtos.LogoutRequest req) {
        String tokenHash = TokenSupport.sha256Hex(req.refreshToken());
        refreshTokenRepo.findByTokenHashForUpdate(tokenHash).ifPresent(rt -> {
            if (rt.getUserId().equals(userId)) {
                rt.markRevoked();
                refreshTokenRepo.save(rt);
            }
        });
        if (req.fcmToken() != null && !req.fcmToken().isBlank()) {
            deviceRepo.deactivateDevice(userId, req.fcmToken().trim());
        }
    }

    @Transactional
    public Instant verifyEmail(AuthDtos.VerifyEmailRequest req, String clientIp) {
        enforceEndpointRateLimit(clientIp);
        Instant now = Instant.now();
        String tokenHash = TokenSupport.sha256Hex(req.token());

        AuthToken unlocked = authTokenRepo.findByTokenHash(tokenHash, AuthTokenType.EMAIL_VERIFY)
                .orElseThrow(() -> new LocketPayException(ErrorCode.AUTH_ACTION_TOKEN_INVALID));

        User user = userRepo.findByIdForUpdate(unlocked.getUserId())
                .orElseThrow(() -> new LocketPayException(ErrorCode.AUTH_ACTION_TOKEN_INVALID));
        if (user.isDeleted()) {
            throw new LocketPayException(ErrorCode.AUTH_ACTION_TOKEN_INVALID);
        }
        if (user.getStatus() == AccountStatus.SUSPENDED) {
            throw new LocketPayException(ErrorCode.AUTH_ACCOUNT_SUSPENDED);
        }

        AuthToken token = authTokenRepo.findByTokenHashForUpdate(tokenHash, AuthTokenType.EMAIL_VERIFY)
                .orElseThrow(() -> new LocketPayException(ErrorCode.AUTH_ACTION_TOKEN_INVALID));
        if (!token.isUsableAt(now)) {
            throw new LocketPayException(ErrorCode.AUTH_ACTION_TOKEN_INVALID);
        }

        token.markUsed(now);
        authTokenRepo.save(token);
        user.markEmailVerified(now);
        userRepo.save(user);
        return user.getEmailVerifiedAt();
    }

    @Transactional
    public void resendVerification(AuthDtos.EmailActionRequest req, String clientIp) {
        enforceEndpointRateLimit(clientIp);
        String email = User.normalizeEmail(req.email());
        enforceEmailActionRateLimit(email);

        Instant now = Instant.now();
        userRepo.findActiveByEmailForUpdate(email).ifPresent(user -> {
            if (user.getStatus() == AccountStatus.ACTIVE
                    && user.getAuthProvider() == AuthProvider.LOCAL
                    && !user.isEmailVerified()) {
                authTokenRepo.invalidateUnusedTokens(user.getId(), AuthTokenType.EMAIL_VERIFY, now);
                String rawToken = issueAuthToken(user.getId(), AuthTokenType.EMAIL_VERIFY, EMAIL_VERIFY_TTL, now);
                TokenSupport.afterCommit(() ->
                        emailSender.sendVerificationEmail(user.getEmail(), user.getDisplayName(), rawToken)
                );
            }
        });
    }

    @Transactional
    public void forgotPassword(AuthDtos.EmailActionRequest req, String clientIp) {
        enforceEndpointRateLimit(clientIp);
        String email = User.normalizeEmail(req.email());
        enforceEmailActionRateLimit(email);

        Instant now = Instant.now();
        userRepo.findActiveByEmailForUpdate(email).ifPresent(user -> {
            if (user.getStatus() == AccountStatus.ACTIVE && user.getAuthProvider() == AuthProvider.LOCAL) {
                authTokenRepo.invalidateUnusedTokens(user.getId(), AuthTokenType.PASSWORD_RESET, now);
                String rawToken = issueAuthToken(user.getId(), AuthTokenType.PASSWORD_RESET, PASSWORD_RESET_TTL, now);
                TokenSupport.afterCommit(() ->
                        emailSender.sendPasswordResetEmail(user.getEmail(), user.getDisplayName(), rawToken)
                );
            }
        });
    }

    @Transactional
    public void resetPassword(AuthDtos.ResetPasswordRequest req, String clientIp) {
        enforceEndpointRateLimit(clientIp);
        validatePasswordLength(req.newPassword());

        Instant now = Instant.now();
        String tokenHash = TokenSupport.sha256Hex(req.token());
        AuthToken unlocked = authTokenRepo.findByTokenHash(tokenHash, AuthTokenType.PASSWORD_RESET)
                .orElseThrow(() -> new LocketPayException(ErrorCode.AUTH_ACTION_TOKEN_INVALID));

        User user = userRepo.findByIdForUpdate(unlocked.getUserId())
                .orElseThrow(() -> new LocketPayException(ErrorCode.AUTH_ACTION_TOKEN_INVALID));
        if (user.isDeleted() || user.getAuthProvider() != AuthProvider.LOCAL) {
            throw new LocketPayException(ErrorCode.AUTH_ACTION_TOKEN_INVALID);
        }
        if (user.getStatus() == AccountStatus.SUSPENDED) {
            throw new LocketPayException(ErrorCode.AUTH_ACCOUNT_SUSPENDED);
        }

        AuthToken token = authTokenRepo.findByTokenHashForUpdate(tokenHash, AuthTokenType.PASSWORD_RESET)
                .orElseThrow(() -> new LocketPayException(ErrorCode.AUTH_ACTION_TOKEN_INVALID));
        if (!token.isUsableAt(now)) {
            throw new LocketPayException(ErrorCode.AUTH_ACTION_TOKEN_INVALID);
        }

        // Hash password only after token and user checks pass (ADR-05 / API-IAM-13)
        String encodedPassword = passwordHasher.hash(req.newPassword());
        token.markUsed(now);
        authTokenRepo.save(token);

        user.resetPassword(encodedPassword, now);
        userRepo.save(user);

        refreshTokenRepo.revokeAllByUserId(user.getId());
        revokeSessionWithOutbox(user.getId(), user.getTokenVersion(), "PASSWORD_RESET");
    }

    private AuthDtos.AuthTokenResponse issueSessionTokens(User user, UUID familyId, Instant now) {
        String accessToken = jwtProvider.generateAccessToken(user.getId(), user.getTokenVersion(), user.getSystemRole());
        String rawRefreshToken = TokenSupport.generateRawToken();
        RefreshToken refreshToken = RefreshToken.issue(
                user.getId(),
                familyId,
                TokenSupport.sha256Hex(rawRefreshToken),
                now.plusSeconds(refreshTtlSeconds),
                now
        );
        refreshTokenRepo.save(refreshToken);
        String resolvedAvatar = avatarUrlResolver.resolve(user.getAvatarKey(), user.getAvatarUrl());
        return new AuthDtos.AuthTokenResponse(
                accessToken,
                rawRefreshToken,
                AuthDtos.UserSummaryDto.from(user, resolvedAvatar)
        );
    }

    private String issueAuthToken(UUID userId, AuthTokenType type, Duration ttl, Instant now) {
        String rawToken = TokenSupport.generateRawToken();
        authTokenRepo.save(AuthToken.issue(userId, type, TokenSupport.sha256Hex(rawToken), now.plus(ttl), now));
        return rawToken;
    }

    private void revokeSessionWithOutbox(UUID userId, int newTokenVersion, String reason) {
        outboxPort.publishSessionRevoked(userId, newTokenVersion, reason);
        TokenSupport.afterCommit(() -> tokenVersionCache.updateMonotonic(userId, newTokenVersion));
    }

    private void enforceEndpointRateLimit(String clientIp) {
        if (!rateLimit.allow("rl:auth:endpoint:" + clientIp, 20, Duration.ofSeconds(60))) {
            throw new LocketPayException(ErrorCode.RATE_LIMITED);
        }
    }

    private void enforceEmailActionRateLimit(String normalizedEmail) {
        String emailHash = TokenSupport.sha256Hex(normalizedEmail);
        if (!rateLimit.allow("rl:auth:email:" + emailHash, 3, Duration.ofMinutes(15))) {
            throw new LocketPayException(ErrorCode.RATE_LIMITED);
        }
    }

    private static void validatePasswordLength(String password) {
        if (password == null || password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new LocketPayException(ErrorCode.AUTH_PASSWORD_INVALID_LENGTH);
        }
    }
}
