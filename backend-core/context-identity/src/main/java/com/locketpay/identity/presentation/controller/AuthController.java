package com.locketpay.identity.presentation.controller;

import com.locketpay.identity.application.service.AuthService;
import com.locketpay.identity.presentation.dto.AuthDtos;
import com.locketpay.shared.api.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthDtos.UserSummaryDto>> register(
            @Valid @RequestBody AuthDtos.RegisterRequest request,
            HttpServletRequest httpRequest
    ) {
        AuthDtos.UserSummaryDto user = authService.register(request, extractClientIp(httpRequest));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Đăng ký thành công, vui lòng kiểm tra email để xác minh tài khoản", user));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthDtos.AuthTokenResponse>> login(
            @Valid @RequestBody AuthDtos.LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Đăng nhập thành công", authService.login(request, extractClientIp(httpRequest))));
    }

    @PostMapping("/google")
    public ResponseEntity<ApiResponse<AuthDtos.AuthTokenResponse>> googleLogin(
            @Valid @RequestBody AuthDtos.GoogleLoginRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Đăng nhập Google thành công", authService.googleLogin(request, extractClientIp(httpRequest))));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthDtos.AuthTokenResponse>> refresh(
            @Valid @RequestBody AuthDtos.RefreshRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Làm mới phiên thành công", authService.refresh(request, extractClientIp(httpRequest))));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody AuthDtos.LogoutRequest request
    ) {
        authService.logout(userId, request);
        return ResponseEntity.ok(ApiResponse.ok("Đăng xuất thành công", null));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse<Map<String, Instant>>> verifyEmail(
            @Valid @RequestBody AuthDtos.VerifyEmailRequest request,
            HttpServletRequest httpRequest
    ) {
        Instant verifiedAt = authService.verifyEmail(request, extractClientIp(httpRequest));
        return ResponseEntity.ok(ApiResponse.ok("Xác minh email thành công", Map.of("emailVerifiedAt", verifiedAt)));
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<ApiResponse<Void>> resendVerification(
            @Valid @RequestBody AuthDtos.EmailActionRequest request,
            HttpServletRequest httpRequest
    ) {
        authService.resendVerification(request, extractClientIp(httpRequest));
        return ResponseEntity.ok(ApiResponse.ok("Nếu email hợp lệ và chưa xác minh, hệ thống đã gửi lại liên kết", null));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Valid @RequestBody AuthDtos.EmailActionRequest request,
            HttpServletRequest httpRequest
    ) {
        authService.forgotPassword(request, extractClientIp(httpRequest));
        return ResponseEntity.ok(ApiResponse.ok("Nếu email tồn tại, hệ thống đã gửi hướng dẫn đặt lại mật khẩu", null));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody AuthDtos.ResetPasswordRequest request,
            HttpServletRequest httpRequest
    ) {
        authService.resetPassword(request, extractClientIp(httpRequest));
        return ResponseEntity.ok(ApiResponse.ok("Đặt lại mật khẩu thành công, vui lòng đăng nhập lại", null));
    }

    private static String extractClientIp(HttpServletRequest request) {
        // Relies on Spring forward-headers-strategy=native for trusted proxy; ignores untrusted client X-Forwarded-For
        return request.getRemoteAddr();
    }
}
