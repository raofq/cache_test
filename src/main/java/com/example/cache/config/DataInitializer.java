package com.example.cache.config;

import com.example.cache.entity.User;
import com.example.cache.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 数据初始化组件
 * 应用启动时自动插入初始数据
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;

    public DataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        // 检查数据库是否为空
        if (userRepository.count() == 0) {
            System.out.println(">>> 初始化数据库，插入测试数据...");
            userRepository.save(new User(null, "张三", 25, "zhangsan@example.com"));
            userRepository.save(new User(null, "李四", 30, "lisi@example.com"));
            userRepository.save(new User(null, "王五", 28, "wangwu@example.com"));
            System.out.println(">>> 测试数据插入完成！");
        } else {
            System.out.println(">>> 数据库已有数据，跳过初始化");
        }
    }
}
