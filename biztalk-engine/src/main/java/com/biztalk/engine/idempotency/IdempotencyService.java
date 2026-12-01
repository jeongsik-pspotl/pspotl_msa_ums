package com.biztalk.engine.idempotency;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class IdempotencyService {

    private final StringRedisTemplate redisTemplate;
    private static final String IDEMPOTENCY_KEY_PREFIX = "biztalk:idempotency:";
    private static final Duration DEFAULT_TTL = Duration.ofHours(24);

    public boolean isFirstRequest(String messageId) {
        String key = IDEMPOTENCY_KEY_PREFIX + messageId;
        Boolean result = redisTemplate.opsForValue().setIfAbsent(key, "PROCESSING", DEFAULT_TTL);
        
        if (Boolean.TRUE.equals(result)) {
            log.debug("First request for messageId: {}", messageId);
            return true;
        } else {
            log.warn("Duplicate request detected for messageId: {}", messageId);
            return false;
        }
    }

    public void markAsCompleted(String messageId) {
        String key = IDEMPOTENCY_KEY_PREFIX + messageId;
        redisTemplate.opsForValue().set(key, "COMPLETED", DEFAULT_TTL);
    }
}
