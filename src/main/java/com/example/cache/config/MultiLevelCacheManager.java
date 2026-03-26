package com.example.cache.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import java.util.concurrent.Callable;

/**
 * 多级缓存管理器
 * 一级缓存：Caffeine（本地缓存）
 * 二级缓存：Redis（分布式缓存）
 */
@Component
public class MultiLevelCacheManager {

    private final CacheManager caffeineCacheManager;
    private final CacheManager redisCacheManager;

    public MultiLevelCacheManager(CacheManager caffeineCacheManager,
                                   @Qualifier("redisCacheManager") CacheManager redisCacheManager) {
        this.caffeineCacheManager = caffeineCacheManager;
        this.redisCacheManager = redisCacheManager;
    }

    /**
     * 从多级缓存中获取数据
     * 先查 Caffeine，再查 Redis，最后查数据库
     */
    public <T> T get(String cacheName, Object key, Callable<T> loader) {
        Cache caffeineCache = caffeineCacheManager.getCache(cacheName);
        Cache redisCache = redisCacheManager.getCache(cacheName);

        // 1. 先查 Caffeine 缓存
        Cache.ValueWrapper caffeineWrapper = caffeineCache != null ? caffeineCache.get(key) : null;
        if (caffeineWrapper != null && caffeineWrapper.get() != null) {
            System.out.println("【命中 Caffeine 缓存】key: " + key);
            return (T) caffeineWrapper.get();
        }

        // 2. 再查 Redis 缓存
        Cache.ValueWrapper redisWrapper = redisCache != null ? redisCache.get(key) : null;
        if (redisWrapper != null && redisWrapper.get() != null) {
            System.out.println("【命中 Redis 缓存】key: " + key);
            // 回写到 Caffeine
            if (caffeineCache != null) {
                caffeineCache.put(key, redisWrapper.get());
            }
            return (T) redisWrapper.get();
        }

        // 3. 缓存未命中，加载数据
        try {
            System.out.println("【缓存未命中，加载数据】key: " + key);
            T value = loader.call();
            if (value != null) {
                // 同时写入两级缓存
                if (redisCache != null) {
                    redisCache.put(key, value);
                }
                if (caffeineCache != null) {
                    caffeineCache.put(key, value);
                }
            }
            return value;
        } catch (Exception e) {
            throw new RuntimeException("加载缓存数据失败", e);
        }
    }

    /**
     * 放入缓存
     */
    public void put(String cacheName, Object key, Object value) {
        Cache caffeineCache = caffeineCacheManager.getCache(cacheName);
        Cache redisCache = redisCacheManager.getCache(cacheName);

        if (caffeineCache != null) {
            caffeineCache.put(key, value);
        }
        if (redisCache != null) {
            redisCache.put(key, value);
        }
        System.out.println("【写入缓存】key: " + key);
    }

    /**
     * 从缓存中删除
     */
    public void evict(String cacheName, Object key) {
        Cache caffeineCache = caffeineCacheManager.getCache(cacheName);
        Cache redisCache = redisCacheManager.getCache(cacheName);

        if (caffeineCache != null) {
            caffeineCache.evict(key);
        }
        if (redisCache != null) {
            redisCache.evict(key);
        }
        System.out.println("【删除缓存】key: " + key);
    }

    /**
     * 清空缓存
     */
    public void clear(String cacheName) {
        Cache caffeineCache = caffeineCacheManager.getCache(cacheName);
        Cache redisCache = redisCacheManager.getCache(cacheName);

        if (caffeineCache != null) {
            caffeineCache.clear();
        }
        if (redisCache != null) {
            redisCache.clear();
        }
        System.out.println("【清空缓存】cacheName: " + cacheName);
    }
}
