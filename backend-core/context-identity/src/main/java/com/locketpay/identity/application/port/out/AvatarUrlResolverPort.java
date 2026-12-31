package com.locketpay.identity.application.port.out;

public interface AvatarUrlResolverPort {
    String resolve(String avatarKey, String oauthAvatarUrl);
}
