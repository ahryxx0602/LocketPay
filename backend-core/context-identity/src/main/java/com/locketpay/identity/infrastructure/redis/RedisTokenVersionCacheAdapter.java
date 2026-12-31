package com.locketpay.identity.infrastructure.redis;

import com.locketpay.identity.application.port.out.TokenVersionCachePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Redis cache for auth:tv:{user_id} with Lua monotonic guard (ADR-05).
 */
@Component
public class RedisTokenVersionCacheAdapter implements TokenVersionCachePort {

    private static final Logger log = LoggerFactory.getLogger(RedisTokenVersionCacheAdapter.class);
    private static final String KEY_PREFIX = "auth:tv:";
    private static final String TTL_SECONDS = "1200";

    private static final DefaultRedisScript<Long> MONOTONIC_SET_SCRIPT = new DefaultRedisScript<>(
            """
            local cur = tonumber(redis.call('GET', KEYS[1]) or '0')
            local nxt = tonumber(ARGV[1])
            if nxt > cur then
              redis.call('SET', KEYS[1], ARGV[1], 'EX', ARGV[2])
              return 1
            end
            return 0
            """,
            Long.class
    );

    private final StringRedisTemplate redisTemplate;

    public RedisTokenVersionCacheAdapter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void updateMonotonic(UUID userId, int newTokenVersion) {
        try {
            redisTemplate.execute(
                    MONOTONIC_SET_SCRIPT,
                    List.of(KEY_PREFIX + userId),
                    String.valueOf(newTokenVersion),
                    TTL_SECONDS
            );
        } catch (Exception ex) {
            // Fail-safe: Outbox EVT-01 & direct DB check in JwtFilter guarantee consistency even when Redis is down.
            log.warn("Synchronous auth:tv cache update failed for userId={}, relying on DB/Outbox recovery", userId, ex);
        }
    }

    @Override
    public Optional<Integer> getTokenVersion(UUID userId) {
        try {
            String raw = redisTemplate.opsForValue().get(KEY_PREFIX + userId);
            return raw == null ? Optional.empty() : Optional.of(Integer.parseInt(raw));
        } catch (Exception ex) {
            log.warn("Redis read failed for auth:tv:{}, falling back to DB", userId, ex);
            return Optional.empty();
        }
    }
}
