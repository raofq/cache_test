package com.example.cache.service;

import com.example.cache.config.MultiLevelCacheManager;
import com.example.cache.entity.User;
import com.example.cache.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 缓存服务层
 * 使用真实 MySQL 数据库进行数据读写，配合多级缓存
 */
@Service
public class CacheService {

    private final UserRepository userRepository;
    private final MultiLevelCacheManager cacheManager;

    public CacheService(UserRepository userRepository, MultiLevelCacheManager cacheManager) {
        this.userRepository = userRepository;
        this.cacheManager = cacheManager;
    }

    /**
     * 根据 ID 获取用户（使用多级缓存）
     */
    public User getUserById(Long id) {
        return cacheManager.get("userCache", id, () -> {
            System.out.println("  >>> 查询数据库获取用户：" + id);
            Optional<User> user = userRepository.findById(id);
            return user.orElse(null);
        });
    }

    /**
     * 保存用户
     */
    public User saveUser(User user) {
        User savedUser = userRepository.save(user);
        // 写入缓存
        cacheManager.put("userCache", savedUser.getId(), savedUser);
        return savedUser;
    }

    /**
     * 更新用户
     */
    public User updateUser(User user) {
        if (user.getId() != null) {
            User updatedUser = userRepository.save(user);
            // 删除缓存，下次查询时会重新加载
            cacheManager.evict("userCache", updatedUser.getId());
            return updatedUser;
        }
        return null;
    }

    /**
     * 删除用户
     */
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
        cacheManager.evict("userCache", id);
    }

    /**
     * 清空所有用户缓存
     */
    public void clearCache() {
        cacheManager.clear("userCache");
    }

    /**
     * 根据 ID 获取用户（直接查询数据库，不使用缓存）
     * 用于对比缓存性能
     */
    public User getUserByIdDirect(Long id) {
        System.out.println("  >>> 【直连数据库】查询用户：" + id);
        Optional<User> user = userRepository.findById(id);
        return user.orElse(null);
    }

    /**
     * 获取所有用户（直接查询数据库，不使用缓存）
     */
    public Map<Long, User> getAllUsersDirect() {
        System.out.println("  >>> 【直连数据库】查询所有用户");
        List<User> users = userRepository.findAll();
        Map<Long, User> userMap = new HashMap<>();
        for (User user : users) {
            userMap.put(user.getId(), user);
        }
        return userMap;
    }
}
