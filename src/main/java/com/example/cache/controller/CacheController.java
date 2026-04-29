package com.example.cache.controller;

import com.example.cache.entity.User;
import com.example.cache.service.CacheService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 缓存测试 Controller
 */
@RestController
@RequestMapping("/api/cache")
public class CacheController {

    private final CacheService cacheService;

    public CacheController(CacheService cacheService) {
        this.cacheService = cacheService;
    }

    /**
     * 根据 ID 获取用户
     * 第一次查询会访问数据库，后续查询会命中缓存
     */
    @GetMapping("/user/{id}")
    public User getUserById(@PathVariable Long id) {
        return cacheService.getUserById(id);
    }

    /**
     * 根据 ID 获取用户（直接查询数据库，不使用缓存）
     * 用于对比缓存性能
     */
    @GetMapping("/user/db/{id}")
    public User getUserByIdDirect(@PathVariable Long id) {
        return cacheService.getUserByIdDirect(id);
    }

    /**
     * 获取所有用户（直接查询数据库，不使用缓存）
     */
    @GetMapping("/users/db")
    public Map<Long, User> getAllUsersDirect() {
        return cacheService.getAllUsersDirect();
    }

    /**
     * 保存用户
     */
    @PostMapping("/user")
    public User saveUser(@RequestBody User user) {
        return cacheService.saveUser(user);
    }

    /**
     * 更新用户
     */
    @PutMapping("/user")
    public User updateUser(@RequestBody User user) {
        return cacheService.updateUser(user);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/user/{id}")
    public void deleteUser(@PathVariable Long id) {
        cacheService.deleteUser(id);
    }

    /**
     * 清空缓存
     */
    @PostMapping("/clear")
    public String clearCache() {
        cacheService.clearCache();
        return "缓存已清空";
    }
}
