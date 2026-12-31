package com.locketpay.identity.application.port.out;

import java.util.Optional;

public interface GoogleTokenVerifierPort {
    record GoogleUserInfo(String sub, String email, String displayName, String pictureUrl) {}

    Optional<GoogleUserInfo> verify(String idToken, String expectedNonce);
}
