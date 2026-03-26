# Caffeine + Redis 多级缓存 Demo

基于 Spring Boot 2.7+ 的多级缓存示例项目，使用 Spring Cache 抽象实现 Caffeine（本地缓存）和 Redis（分布式缓存）的多级缓存。

## 项目结构

```
cache_test/
├── src/main/java/com/example/cache/
│   ├── CacheDemoApplication.java    # 启动类
│   ├── config/
│   │   └── CacheConfig.java         # Spring Cache 配置
│   ├── controller/
│   │   └── CacheController.java     # 测试接口
│   ├── entity/
│   │   └── User.java                # 用户实体
│   └── service/
│       └── CacheService.java        # 缓存服务层（使用 @Cacheable 等注解）
├── src/main/resources/
│   └── application.yml              # 配置文件
├── src/test/java/com/example/cache/
│   └── CacheServiceTest.java        # 单元测试
├── pom.xml                          # Maven 配置
└── README.md
```

## 多级缓存原理

Spring Cache 支持同时配置多个 CacheManager，默认使用 Caffeine 作为一级缓存，Redis 作为二级缓存。

### 使用的注解

- `@Cacheable`: 查询缓存，没有则执行方法并写入缓存
- `@CachePut`: 总是执行方法，并将结果写入缓存（用于更新）
- `@CacheEvict`: 删除缓存

## 快速开始

### 1. 启动 Redis

```bash
# 使用 Docker 启动
docker run -d -p 6379:6379 redis:latest

# 或直接使用本地 Redis
redis-server
```

### 2. 清除 Redis 旧数据（重要）

```bash
redis-cli FLUSHALL
```

### 3. 启动应用

```bash
cd cache_test
mvn clean package -DskipTests
java -jar target/cache-demo-1.0.0-SNAPSHOT.jar
```

### 4. 测试接口

```bash
# 获取用户（第一次查询，访问数据库）
curl http://localhost:8080/api/cache/user/1

# 获取用户（第二次查询，命中缓存）
curl http://localhost:8080/api/cache/user/1

# 保存用户
curl -X POST http://localhost:8080/api/cache/user \
  -H "Content-Type: application/json" \
  -d '{"name":"新用户","age":22,"email":"new@example.com"}'

# 更新用户
curl -X PUT http://localhost:8080/api/cache/user \
  -H "Content-Type: application/json" \
  -d '{"id":1,"name":"张三更新","age":26,"email":"zhangsan_new@example.com"}'

# 删除用户
curl -X DELETE http://localhost:8080/api/cache/user/1

# 清空缓存
curl -X POST http://localhost:8080/api/cache/clear
```

## 控制台输出示例

```
【查询数据库】获取用户：1
【保存用户】User{id=1234567890, name='新用户', age=22, email='new@example.com'}
【更新用户】User{id=1, name='张三更新', age=26, email='zhangsan_new@example.com'}
【删除用户】id: 1
【清空缓存】
```

## 配置说明

### Redis 配置

- `entryTtl`: 30 分钟过期
- 使用 `GenericJackson2JsonRedisSerializer` 自动处理类型信息
- Key 使用 String 序列化

### 缓存注解说明

| 注解 | 说明 | 使用场景 |
|------|------|----------|
| `@Cacheable` | 先查缓存，没有则执行方法并写入 | 查询操作 |
| `@CachePut` | 总是执行方法，并将结果写入缓存 | 更新操作 |
| `@CacheEvict` | 删除缓存 | 删除操作 |

## 扩展建议

1. **缓存穿透**: 添加 `unless = "#result == null"` 避免缓存空值
2. **缓存雪崩**: 设置随机过期时间
3. **缓存一致性**: 使用 `@CachePut` 和 `@CacheEvict` 保证数据一致性
4. **条件缓存**: 使用 `condition` 和 `unless` 参数控制缓存条件
