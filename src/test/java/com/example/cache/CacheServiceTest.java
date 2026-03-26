package com.example.cache;

import com.example.cache.entity.User;
import com.example.cache.service.CacheService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 缓存服务测试
 */
@SpringBootTest
public class CacheServiceTest {

    @Autowired
    private CacheService cacheService;

    @Test
    public void testGetUserById() {
        // 第一次查询，应该访问数据库
        User user1 = cacheService.getUserById(1L);
        assertNotNull(user1);
        assertEquals("张三", user1.getName());

        // 第二次查询，应该命中缓存
        User user2 = cacheService.getUserById(1L);
        assertNotNull(user2);
        assertEquals(user1.getId(), user2.getId());
    }

    @Test
    public void testSaveUser() {
        User newUser = new User(null, "测试用户", 20, "test@example.com");
        User savedUser = cacheService.saveUser(newUser);
        assertNotNull(savedUser.getId());

        // 验证可以从缓存中获取
        User cachedUser = cacheService.getUserById(savedUser.getId());
        assertNotNull(cachedUser);
        assertEquals("测试用户", cachedUser.getName());
    }

    @Test
    public void testDeleteUser() {
        // 先保存
        User newUser = new User(null, "删除测试", 25, "delete@example.com");
        User savedUser = cacheService.saveUser(newUser);

        // 删除
        cacheService.deleteUser(savedUser.getId());

        // 验证删除后获取不到
        User deletedUser = cacheService.getUserById(savedUser.getId());
        assertNull(deletedUser);
    }
}
