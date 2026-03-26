package com.example.cache.service;

import com.example.cache.config.MultiLevelCacheManager;
import com.example.cache.entity.User;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 缓存服务层
 * 模拟从数据库查询数据，使用多级缓存
 */
@Service
public class CacheService {

    // 模拟数据库
    private final Map<Long, User> database = new ConcurrentHashMap<>();

    private final MultiLevelCacheManager cacheManager;

    public CacheService(MultiLevelCacheManager cacheManager) {
        this.cacheManager = cacheManager;
        // 初始化一些测试数据
        database.put(1L, new User(1L, "张三", 25, "zhangsan@example.com"));
        database.put(2L, new User(2L, "李四", 30, "lisi@example.com"));
        database.put(3L, new User(3L, "王五", 28, "wangwu@example.com"));
    }

    /**
     * 根据 ID 获取用户（使用多级缓存）
     */
    public User getUserById(Long id) {
        return cacheManager.get("userCache", id, () -> {
            // 模拟数据库查询延迟
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println("  >>> 查询数据库获取用户：" + id);
            return database.get(id);
        });
    }

    /**
     * 保存用户
     */
    public User saveUser(User user) {
        // 模拟生成 ID
        if (user.getId() == null) {
            user.setId(System.currentTimeMillis());
        }
        database.put(user.getId(), user);
        // 写入缓存
        cacheManager.put("userCache", user.getId(), user);
        return user;
    }

    /**
     * 更新用户
     */
    public User updateUser(User user) {
        if (user.getId() != null) {
            database.put(user.getId(), user);
            // 删除缓存，下次查询时会重新加载
            cacheManager.evict("userCache", user.getId());
        }
        return user;
    }

    /**
     * 删除用户
     */
    public void deleteUser(Long id) {
        database.remove(id);
        cacheManager.evict("userCache", id);
    }

    /**
     * 清空所有用户缓存
     */
    public void clearCache() {
        cacheManager.clear("userCache");
    }
}
