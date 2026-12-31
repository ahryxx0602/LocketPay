package com.locketpay.identity.presentation.dto;

import com.locketpay.identity.domain.model.AccountStatus;
import com.locketpay.identity.domain.model.AuthProvider;
import com.locketpay.identity.domain.model.SystemRole;
import com.locketpay.identity.domain.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public final class AuthDtos {

    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank @Email String email,
            @NotBlank String password,
            @NotBlank @Size(min = 1, max = 100) String displayName
    ) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record GoogleLoginRequest(
            @NotBlank String idToken,
            String nonce
    ) {}

    public record RefreshRequest(
            @NotBlank String refreshToken
    ) {}

    public record LogoutRequest(
            @NotBlank String refreshToken,
            String fcmToken
    ) {}

    public record VerifyEmailRequest(
            @NotBlank String token
    ) {}

    public record EmailActionRequest(
            @NotBlank @Email String email
    ) {}

    public record ResetPasswordRequest(
            @NotBlank String token,
            @NotBlank String newPassword
    ) {}

    public record UserSummaryDto(
            UUID id,
            String email,
            String displayName,
            String avatarUrl,
            AuthProvider authProvider,
            SystemRole systemRole,
            AccountStatus status,
            Instant emailVerifiedAt,
            Instant tier2MultimodalConsentAt
    ) {
        public static UserSummaryDto from(User u, String resolvedAvatarUrl) {
            return new UserSummaryDto(
                    u.getId(),
                    u.getEmail(),
                    u.getDisplayName(),
                    resolvedAvatarUrl,
                    u.getAuthProvider(),
                    u.getSystemRole(),
                    u.getStatus(),
                    u.getEmailVerifiedAt(),
                    u.getTier2MultimodalConsentAt()
            );
        }
    }

    public record AuthTokenResponse(
            String accessToken,
            String refreshToken,
            UserSummaryDto user
    ) {}
}
