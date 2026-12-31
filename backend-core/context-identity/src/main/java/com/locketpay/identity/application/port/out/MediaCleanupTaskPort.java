package com.locketpay.identity.application.port.out;

public interface MediaCleanupTaskPort {
    void enqueueAvatarDeletion(String objectKey, String reason);
}
