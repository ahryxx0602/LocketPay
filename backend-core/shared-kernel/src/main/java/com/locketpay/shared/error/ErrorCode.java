package com.locketpay.shared.error;

import org.springframework.http.HttpStatus;

/**
 * Canonical API error codes synchronized with docs/04-api-and-events/01.api-conventions-and-errors.md.
 */
public enum ErrorCode {
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Dữ liệu đầu vào không hợp lệ"),
    AUTH_EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "Email đã được đăng ký bởi tài khoản đang hoạt động"),
    AUTH_PASSWORD_INVALID_LENGTH(HttpStatus.BAD_REQUEST, "Mật khẩu phải từ 8 ký tự và không vượt quá 72 bytes UTF-8"),
    AUTH_INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không chính xác"),
    AUTH_GOOGLE_TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "Google id_token không hợp lệ hoặc đã hết hạn"),
    AUTH_REFRESH_TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "Refresh Token hết hạn hoặc đã bị thu hồi"),
    AUTH_TOKEN_REUSE_DETECTED(HttpStatus.UNAUTHORIZED, "Phát hiện dùng lại Refresh Token đã xoay vòng"),
    AUTH_ACTION_TOKEN_INVALID(HttpStatus.BAD_REQUEST, "Token xác minh hoặc đặt lại mật khẩu không hợp lệ hoặc đã hết hạn"),
    AUTH_EMAIL_NOT_VERIFIED(HttpStatus.FORBIDDEN, "Tài khoản chưa xác minh địa chỉ email"),
    AUTH_ACCOUNT_SUSPENDED(HttpStatus.FORBIDDEN, "Tài khoản đã bị tạm khóa"),
    AUTH_UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Yêu cầu xác thực"),
    FORBIDDEN_SYSTEM_ADMIN_ONLY(HttpStatus.FORBIDDEN, "Chỉ SYSTEM_ADMIN mới có quyền truy cập"),
    CANNOT_DELETE_SYSTEM_ADMIN(HttpStatus.FORBIDDEN, "Không thể tự xóa tài khoản SYSTEM_ADMIN qua endpoint này"),
    INVALID_IMAGE_KEY(HttpStatus.FORBIDDEN, "Key ảnh không hợp lệ hoặc không thuộc quyền sở hữu"),
    RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "Vượt ngưỡng giới hạn tần suất gọi API"),
    APP_UPGRADE_REQUIRED(HttpStatus.UPGRADE_REQUIRED, "Vui lòng cập nhật ứng dụng lên phiên bản mới nhất"),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi hệ thống nội bộ");

    private final HttpStatus status;
    private final String defaultMessage;

    ErrorCode(HttpStatus status, String defaultMessage) {
        this.status = status;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
