# PostgreSQL Cache Demo

本项目演示如何使用 PostgreSQL 替代 Redis 作为缓存解决方案。项目参考 [I Replaced Redis with PostgreSQL (And It's Faster)](https://dev.to/polliog/i-replaced-redis-with-postgresql-and-its-faster-4942) 实现。

## 核心特性

- **UNLOGGED 表**：使用 PostgreSQL 的 `UNLOGGED TABLE` 创建不记录 WAL 的缓存表，性能接近 Redis
- **多种数据结构支持**：
  - KV（键值对）
  - Hash（哈希表）
  - List（列表）
- **过期机制**：支持键的过期时间设置
- **JSON 序列化**：使用 Jackson 进行对象序列化

## 项目结构

```
src/main/java/com/jjh/
├── PgsqlCacheDemoApplication.java    # Spring Boot 启动类
├── demos/web/
│   ├── BasicController.java          # 基础控制器示例
│   ├── PathVariableController.java   # 路径变量控制器示例
│   └── User.java                     # 用户实体类
└── pgsql/
    ├── config/
    │   └── PgsqlCacheConfig.java     # 缓存表初始化配置
    ├── operations/
    │   ├── ValueOperations.java      # KV 操作接口
    │   ├── ValueOperationsImpl.java  # KV 操作实现
    │   ├── HashOperations.java       # Hash 操作接口
    │   ├── HashOperationsImpl.java   # Hash 操作实现
    │   ├── ListOperations.java       # List 操作接口
    │   └── ListOperationsImpl.java   # List 操作实现
    ├── serializer/
    │   └── JacksonSerializer.java    # JSON 序列化工具
    └── template/
        └── PgsqlTemplate.java        # 缓存操作模板类
```

## 数据库表结构

项目启动时会自动创建以下 `UNLOGGED` 表：

### 1. KV 表（pgsql_kv）
```sql
CREATE UNLOGGED TABLE pgsql_kv (
    key VARCHAR(255) PRIMARY KEY,
    value TEXT NOT NULL,
    expire_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);
```

### 2. Hash 表（pgsql_hash）
```sql
CREATE UNLOGGED TABLE pgsql_hash (
    key VARCHAR(255) NOT NULL,
    field VARCHAR(255) NOT NULL,
    value TEXT NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    PRIMARY KEY (key, field)
);
```

### 3. List 表（pgsql_list）
```sql
CREATE UNLOGGED TABLE pgsql_list (
    id BIGSERIAL PRIMARY KEY,
    key VARCHAR(255) NOT NULL,
    value TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);
```

## API 使用示例

### ValueOperations（KV 操作）

```java
@Autowired
private PgsqlTemplate pgsqlTemplate;

// 设置缓存（永不过期）
pgsqlTemplate.opsForValue().set("key", "value");

// 设置缓存（带过期时间）
pgsqlTemplate.opsForValue().set("key", "value", 60, TimeUnit.SECONDS);

// 获取缓存
String value = pgsqlTemplate.opsForValue().get("key", String.class);

// 检查键是否存在
boolean exists = pgsqlTemplate.opsForValue().exists("key");

// 删除键
boolean deleted = pgsqlTemplate.opsForValue().delete("key");

// 设置过期时间
boolean expired = pgsqlTemplate.opsForValue().expire("key", 60, TimeUnit.SECONDS);

// 获取剩余生存时间
long ttl = pgsqlTemplate.opsForValue().ttl("key");
```

### HashOperations（Hash 操作）

```java
// 设置 Hash 字段
pgsqlTemplate.opsForHash().hset("user:1", "name", "张三");
pgsqlTemplate.opsForHash().hset("user:1", "age", 25);

// 获取 Hash 字段
String name = pgsqlTemplate.opsForHash().hget("user:1", "name", String.class);

// 删除 Hash 字段
pgsqlTemplate.opsForHash().hdel("user:1", "name", "age");

// 获取 Hash 所有字段
List<String> allFields = pgsqlTemplate.opsForHash().hgetall("user:1", String.class);

// 检查字段是否存在
boolean exists = pgsqlTemplate.opsForHash().hexists("user:1", "name");

// 获取 Hash 长度
long len = pgsqlTemplate.opsForHash().hlen("user:1");
```

### ListOperations（List 操作）

```java
// 从左侧插入
pgsqlTemplate.opsForList().lpush("queue", "task1", "task2");

// 从右侧插入
pgsqlTemplate.opsForList().rpush("queue", "task3");

// 从左侧弹出
String task = pgsqlTemplate.opsForList().lpop("queue", String.class);

// 从右侧弹出
String task = pgsqlTemplate.opsForList().rpop("queue", String.class);

// 获取指定范围的元素
List<String> tasks = pgsqlTemplate.opsForList().lrange("queue", 0, 9, String.class);

// 获取列表长度
long len = pgsqlTemplate.opsForList().llen("queue");
```

## 配置说明

在 `application.properties` 中配置 PostgreSQL 连接：

```properties
server.port=8080

# PostgreSQL 数据库配置
spring.datasource.url=jdbc:postgresql://localhost:5432/your_database
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.datasource.driver-class-name=org.postgresql.Driver
spring.datasource.hikari.schema=your_schema
```

## 性能优势

| 特性 | 描述 |
|------|------|
| UNLOGGED 表 | 不写入 WAL 日志，写入速度更快 |
| 单一数据库 | 减少维护成本，不再需要独立的 Redis 服务 |
| 成本节约 | 移除 Redis 可节省云服务费用 |
| 数据一致性 | 与主数据库共享事务，无需额外同步 |

## 运行项目

```bash
# 构建项目
mvn clean package

# 运行项目
java -jar target/pgsql-cache-demo-0.0.1-SNAPSHOT.jar

# 或使用 Maven 运行
mvn spring-boot:run
```

访问 http://localhost:8080 即可测试应用。

## License

Apache License 2.0
