package com.locketpay.identity.infrastructure.redis;

import com.locketpay.identity.application.port.out.RateLimitPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Component
public class RedisRateLimitAdapter implements RateLimitPort {

    private static final Logger log = LoggerFactory.getLogger(RedisRateLimitAdapter.class);

    private static final DefaultRedisScript<Long> SLIDING_WINDOW_SCRIPT = new DefaultRedisScript<>(
            """
            local now = tonumber(ARGV[1])
            local window_ms = tonumber(ARGV[2])
            local limit = tonumber(ARGV[3])
            local member = ARGV[4]
            local ttl_sec = tonumber(ARGV[5])
            redis.call('ZREMRANGEBYSCORE', KEYS[1], 0, now - window_ms)
            local count = redis.call('ZCARD', KEYS[1])
            if count >= limit then
              return 0
            end
            redis.call('ZADD', KEYS[1], now, member)
            redis.call('EXPIRE', KEYS[1], ttl_sec)
            return 1
            """,
            Long.class
    );

    private final StringRedisTemplate redisTemplate;

    public RedisRateLimitAdapter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean allow(String key, int maxRequests, Duration window) {
        try {
            long nowMs = System.currentTimeMillis();
            long windowMs = window.toMillis();
            long ttlSec = Math.max(1L, window.toSeconds() + 5L);
            Long result = redisTemplate.execute(
                    SLIDING_WINDOW_SCRIPT,
                    List.of(key),
                    String.valueOf(nowMs),
                    String.valueOf(windowMs),
                    String.valueOf(maxRequests),
                    nowMs + "-" + UUID.randomUUID(),
                    String.valueOf(ttlSec)
            );
            return result != null && result == 1L;
        } catch (Exception ex) {
            log.warn("Rate limit check degraded (Redis unavailable) for key={}", key, ex);
            return true;
        }
    }
}
