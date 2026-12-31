package com.locketpay.shared.error;

/**
 * Base runtime exception carrying canonical ErrorCode for GlobalExceptionHandler.
 */
public class LocketPayException extends RuntimeException {

    private final ErrorCode errorCode;

    public LocketPayException(ErrorCode errorCode) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
    }

    public LocketPayException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
