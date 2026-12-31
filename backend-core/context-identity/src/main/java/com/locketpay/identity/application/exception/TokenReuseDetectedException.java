package com.locketpay.identity.application.exception;

import com.locketpay.shared.error.ErrorCode;
import com.locketpay.shared.error.LocketPayException;

/**
 * Thrown when a ROTATED refresh token is reused; transactions must NOT rollback on this exception
 * so the revoked token family and incremented token_version are persisted.
 */
public class TokenReuseDetectedException extends LocketPayException {
    public TokenReuseDetectedException() {
        super(ErrorCode.AUTH_TOKEN_REUSE_DETECTED);
    }
}
