package com.zyk.idletrade.util;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Collections;

/**
 * 基于 Redis 的简单分布式锁：SET NX EX 加锁，Lua 脚本「校验持有者后删除」解锁。
 * 适用于单机 / 多实例下对临界区做互斥（本项目用于并发付款防超卖的兜底）。
 */
@Component
@RequiredArgsConstructor
public class RedisLockUtil {

    private final StringRedisTemplate stringRedisTemplate;

    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end",
            Long.class);

    /** 尝试加锁，成功返回 true；value 用于标识锁持有者 */
    public boolean tryLock(String key, String value, long expireSeconds) {
        Boolean ok = stringRedisTemplate.opsForValue().setIfAbsent(key, value, Duration.ofSeconds(expireSeconds));
        return Boolean.TRUE.equals(ok);
    }

    /** 释放锁：只有持有者才能删，避免误删别人的锁 */
    public void unlock(String key, String value) {
        stringRedisTemplate.execute(UNLOCK_SCRIPT, Collections.singletonList(key), value);
    }
}
