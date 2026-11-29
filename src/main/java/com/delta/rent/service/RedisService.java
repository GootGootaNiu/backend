package com.delta.rent.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * Redis 操作服务。
 *
 * <p>只封装本项目需要的缓存、令牌、防重复提交、分布式锁能力，避免业务代码直接操作 RedisTemplate。</p>
 */
@Service
public class RedisService {

    /** Spring 提供的字符串 Redis 模板 */
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 写入缓存并设置过期时间。
     *
     * @param key     缓存键
     * @param value   缓存值
     * @param seconds 过期秒数
     */
    public void set(String key, String value, long seconds) {
        stringRedisTemplate.opsForValue().set(key, value, seconds, TimeUnit.SECONDS);
    }

    /**
     * 读取缓存。
     *
     * @param key 缓存键
     * @return 缓存值，不存在时返回 null
     */
    public String get(String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }

    /**
     * 删除缓存。
     *
     * @param key 缓存键
     */
    public void delete(String key) {
        stringRedisTemplate.delete(key);
    }

    /**
     * 判断缓存是否存在。
     *
     * @param key 缓存键
     * @return true 存在
     */
    public boolean hasKey(String key) {
        Boolean result = stringRedisTemplate.hasKey(key);
        return result != null && result;
    }

    /**
     * 仅当 key 不存在时写入，用于防重复提交和分布式锁。
     *
     * @param key     键
     * @param value   值
     * @param seconds 过期秒数
     * @return true 写入成功，false 已存在
     */
    public boolean setIfAbsent(String key, String value, long seconds) {
        Boolean result = stringRedisTemplate.opsForValue().setIfAbsent(key, value, seconds, TimeUnit.SECONDS);
        return result != null && result;
    }

    /**
     * 尝试获取分布式锁。
     *
     * @param lockKey 锁键
     * @param seconds 锁过期秒数
     * @return true 获取成功
     */
    public boolean tryLock(String lockKey, long seconds) {
        return setIfAbsent(lockKey, "1", seconds);
    }

    /**
     * 释放分布式锁。
     *
     * <p>演示项目直接删除；生产环境建议使用 Lua 脚本校验持有者后再删除。</p>
     *
     * @param lockKey 锁键
     */
    public void unlock(String lockKey) {
        stringRedisTemplate.delete(lockKey);
    }
}
