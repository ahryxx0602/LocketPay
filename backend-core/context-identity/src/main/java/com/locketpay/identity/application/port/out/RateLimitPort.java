package com.locketpay.identity.application.port.out;

import java.time.Duration;

public interface RateLimitPort {
    boolean allow(String key, int maxRequests, Duration window);
}
