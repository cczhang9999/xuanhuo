package com.yabo.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisStringCommands;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;

/**
 * redis全局锁
 * @author piking
 *
 */
@Component
public class RedisLock {

    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 全局锁前缀，统一管理
     */
    private final String globalLock = "global:lock:";
    /**
     * 默认全局锁失效时间1天
     */
    private final long lockExpireTime = 86400L;

    @Autowired
    private RedisTemplate redisTemplate;


    /**
     *	加锁
     * @param lockKey
     * @param value
     * @return
     */
    public boolean tryLock(String lockKey, String value) {
        return tryLock(lockKey, value, lockExpireTime);
    }

    /**
     *	加锁
     * @param lockKey
     * @param value
     * @param expireTime：单位-秒
     * @return
     */
    public boolean tryLock(String lockKey, String value, long expireTime) {
        return privateTryLock(this.globalLock.concat(lockKey), value, expireTime);
    }

    private boolean privateTryLock(
            String lockKey, String value, long expireTime) {

        if (expireTime <= 0) {
            throw new IllegalArgumentException("锁过期时间必须大于0");
        }

        try {
            Boolean result = (Boolean) redisTemplate.execute(
                    (RedisCallback<Boolean>) connection ->
                            connection.set(
                                    lockKey.getBytes(StandardCharsets.UTF_8),
                                    value.getBytes(StandardCharsets.UTF_8),
                                    Expiration.seconds(expireTime),
                                    RedisStringCommands.SetOption.SET_IF_ABSENT
                            )
            );

            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            logger.error("Redis加锁异常，key={}", lockKey, e);
            throw new IllegalStateException("Redis加锁失败", e);
        }
    }


    /**
     * 	解锁
     * @param lockKey
     * @param value
     * @return
     */
    public boolean releaseLock(String lockKey, String value) {
        return privateReleaseLock(this.globalLock.concat(lockKey),value);
    }
    private boolean privateReleaseLock(String lockKey,String value) {
        try {
            return (boolean) redisTemplate.execute(new RedisCallback<Boolean>() {
                public Boolean doInRedis(RedisConnection connection) throws DataAccessException {
                    byte[] hasValue = connection.get(lockKey.getBytes());
                    if(Objects.nonNull(hasValue) && hasValue.length > 0 && Arrays.equals(hasValue,value.getBytes())) {
                        connection.del(lockKey.getBytes());
                        return true;
                    }
                    return false;
                }
            });

        } catch (Exception e) {
            logger.error("Redis解锁异常，key={}", lockKey, e);
        }
        return false;
    }


}
