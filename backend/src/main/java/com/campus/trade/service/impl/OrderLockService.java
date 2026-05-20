package com.campus.trade.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class OrderLockService {

    private static final String ORDER_LOCK_PREFIX = "order:lock:";

    private final RedisTemplate<String, Object> redisTemplate;

    public boolean tryLock(Long goodsId, Long buyerId) {
        String key = ORDER_LOCK_PREFIX + goodsId;
        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(key, String.valueOf(buyerId), 30, TimeUnit.MINUTES);
        return Boolean.TRUE.equals(success);
    }

    public void releaseLock(Long goodsId) {
        String key = ORDER_LOCK_PREFIX + goodsId;
        redisTemplate.delete(key);
    }

    public Long getLockHolder(Long goodsId) {
        String key = ORDER_LOCK_PREFIX + goodsId;
        Object value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return null;
        }
        return Long.valueOf(value.toString());
    }

    public boolean isLocked(Long goodsId) {
        String key = ORDER_LOCK_PREFIX + goodsId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
}
