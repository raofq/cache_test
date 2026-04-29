# QWEN.md - 项目上下文文档

## 项目概述

**项目名称**: cache-demo  
**项目类型**: Java Spring Boot 多级缓存示例项目  
**技术栈**: Spring Boot 2.7.18 + Caffeine + Redis

这是一个演示 **Caffeine（本地缓存）+ Redis（分布式缓存）** 多级缓存实现的示例项目。项目使用 Spring Cache 抽象，实现了两级缓存的协同工作：

- **一级缓存**: Caffeine - 本地进程内缓存，速度快
- **二级缓存**: Redis - 分布式缓存，支持多实例共享

## 项目结构

```
cache_test/
├── src/main/java/com/example/cache/
│   ├── CacheDemoApplication.java    # 启动类（@EnableCaching）
│   ├── config/
│   │   ├── CaffeineConfig.java      # Caffeine 本地缓存配置
│   │   ├── RedisConfig.java         # Redis 缓存配置
│   │   └── MultiLevelCacheManager.java  # 多级缓存管理器（核心）
│   ├── controller/
│   │   └── CacheController.java     # REST API 控制器
│   ├── entity/
│   │   └── User.java                # 用户实体（实现 Serializable）
│   └── service/
│       └── CacheService.java        # 缓存服务层
├── src/main/resources/
│   └── application.yml              # 应用配置
├── src/test/java/com/example/cache/
│   └── CacheServiceTest.java        # 单元测试
├── pom.xml                          # Maven 配置
├── README.md                        # 项目说明
└── QWEN.md                          # 上下文文档
```

## 核心组件说明

### 1. MultiLevelCacheManager（核心）

位于 `src/main/java/com/example/cache/config/MultiLevelCacheManager.java`

负责管理两级缓存的读写逻辑：
- **get()**: 先查 Caffeine → 再查 Redis → 最后加载数据并回写两级缓存
- **put()**: 同时写入 Caffeine 和 Redis
- **evict()**: 同时删除两级缓存
- **clear()**: 清空指定缓存

### 2. 缓存配置

| 配置类 | 作用 | 关键配置 |
|--------|------|----------|
| `CaffeineConfig` | 本地缓存 | expireAfterWrite=30min, maximumSize=1000 |
| `RedisConfig` | 分布式缓存 | entryTtl=30min, JSON 序列化 |

### 3. REST API 端点

| 端点 | 方法 | 说明 |
|------|------|------|
| `/api/cache/user/{id}` | GET | 根据 ID 获取用户（使用多级缓存） |
| `/api/cache/user/db/{id}` | GET | 根据 ID 获取用户（**直连数据库**，不使用缓存） |
| `/api/cache/users/db` | GET | 获取所有用户（**直连数据库**，不使用缓存） |
| `/api/cache/user` | POST | 保存用户 |
| `/api/cache/user` | PUT | 更新用户 |
| `/api/cache/user/{id}` | DELETE | 删除用户 |
| `/api/cache/clear` | POST | 清空缓存 |

## 构建和运行

### 环境要求

- JDK 1.8+
- Maven 3.6+
- Redis 服务器（localhost:6379）

### 启动 Redis

```bash
# 使用 Docker
docker run -d -p 6379:6379 redis:latest

# 或使用本地 Redis
redis-server
```

### 构建项目

```bash
mvn clean package -DskipTests
```

### 运行应用

```bash
java -jar target/cache-demo-1.0.0-SNAPSHOT.jar
```

### 运行测试

```bash
mvn test
```

## 开发约定

### 编码风格

- 使用 Java 8 语法
- 遵循 Spring Boot 最佳实践
- 实体类实现 `Serializable` 接口以支持 Redis 序列化
- 使用构造函数注入依赖（非字段注入）

### 缓存使用规范

1. **缓存命名**: 使用有意义的缓存名称（如 `userCache`）
2. **过期策略**: 统一设置为 30 分钟过期
3. **空值处理**: 禁止缓存 null 值
4. **一致性**: 更新/删除操作需同步清理缓存

### 测试实践

- 使用 `@SpringBootTest` 进行集成测试
- 测试覆盖缓存命中场景（首次查询 vs 二次查询）
- 验证缓存写入、删除、清空操作

## 常见问题排查

### 缓存未生效

1. 检查 Redis 是否正常运行：`redis-cli ping`
2. 检查 `application.yml` 中 Redis 配置
3. 确认启动类有 `@EnableCaching` 注解

### 序列化错误

- 确保实体类实现 `Serializable` 接口
- Redis 配置使用 `GenericJackson2JsonRedisSerializer`

### 缓存不一致

- 更新操作使用 `evict()` 删除缓存而非直接 `put()`
- 确保删除操作同时清理两级缓存

## 扩展建议

1. **缓存穿透**: 添加 `unless = "#result == null"` 避免缓存空值
2. **缓存雪崩**: 设置随机过期时间
3. **缓存击穿**: 对热点 key 使用互斥锁
4. **监控**: 添加缓存命中率统计
