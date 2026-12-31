package com.locketpay.identity.application.port.out;

import com.locketpay.identity.domain.model.DevicePlatform;

import java.util.UUID;

public interface UserDeviceRepositoryPort {
    void upsertDevice(UUID userId, String fcmToken, DevicePlatform platform);
    void deactivateDevice(UUID userId, String fcmToken);
    void deactivateAllByUserId(UUID userId);
}
