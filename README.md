# Redorient Backend

这是一个基于 Spring Boot 3.1 的后端服务项目，提供搜索相关的 API 接口。

## 🚀 技术栈

- **Java 17** - 编程语言
- **Spring Boot 3.1.5** - 主框架
- **Spring Data JPA** - 数据持久层
- **Spring Data Redis** - Redis 缓存
- **MySQL 8.0** - 关系型数据库
- **Maven** - 项目构建工具
- **Lombok** - 减少样板代码

## 📦 项目结构

```
src/
├── main/
│   ├── java/com/redorient/
│   │   ├── RedorientApplication.java    # 主启动类
│   │   ├── controller/
│   │   │   └── SearchController.java    # 搜索控制器
│   │   └── config/
│   │       ├── RedisConfig.java         # Redis 配置
│   │       └── WebConfig.java           # Web 配置（跨域等）
│   └── resources/
│       └── application.yml              # 应用配置文件
└── test/                               # 测试代码
```

## 🔧 环境要求

- **Java 17+**
- **Maven 3.6+**
- **MySQL 8.0+**
- **Redis 6.0+**

## 📋 API 接口

### 搜索接口

**GET** `/api/search`
- 参数：`keyword` (可选) - 搜索关键词
- 返回：搜索结果

**POST** `/api/search`
- 请求体：`{"keyword": "搜索词"}`
- 返回：搜索结果

### 健康检查

**GET** `/api/search/health`
- 返回：服务健康状态和 Redis 连接状态

## 🛠️ 快速开始

### 1. 环境准备

确保本地已安装并启动：
- MySQL (端口 3306)
- Redis (端口 6379)

### 2. 数据库配置

创建数据库：
```sql
CREATE DATABASE redorient CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. 修改配置

根据实际环境修改 `src/main/resources/application.yml` 中的数据库和 Redis 配置：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/redorient
    username: root
    password: 你的密码
  data:
    redis:
      host: localhost
      port: 6379
      password: 你的Redis密码（如果有）
```

### 4. 运行项目

```bash
# 编译和运行
mvn clean spring-boot:run

# 或者先打包再运行
mvn clean package
java -jar target/redorient-be-0.0.1-SNAPSHOT.jar
```

### 5. 测试接口

服务启动后，访问：
- **搜索接口**: http://localhost:8080/api/search?keyword=hello
- **健康检查**: http://localhost:8080/api/search/health
- **Spring Boot Actuator**: http://localhost:8080/api/actuator/health

## 🔍 接口示例

### GET 请求示例
```bash
curl "http://localhost:8080/api/search?keyword=hello"
```

### POST 请求示例
```bash
curl -X POST "http://localhost:8080/api/search" \
  -H "Content-Type: application/json" \
  -d '{"keyword": "hello"}'
```

### 响应示例
```json
{
  "keyword": "hello",
  "message": "Hello World! 你搜索了: hello",
  "timestamp": "2025-09-29 21:30:00",
  "status": "success"
}
```

## 📝 开发说明

### 跨域配置
项目已配置允许所有来源的跨域请求，适合开发环境使用。

### Redis 集成
- 每次搜索会记录时间戳到 Redis
- 健康检查接口会测试 Redis 连接状态

### 数据库配置
- 使用 Hibernate 自动更新数据库结构 (`ddl-auto: update`)
- 开启 SQL 日志便于调试

## 🐛 常见问题

1. **数据库连接失败**：检查 MySQL 服务是否启动，用户名密码是否正确
2. **Redis 连接失败**：检查 Redis 服务是否启动，端口是否正确
3. **端口占用**：可以在 `application.yml` 中修改服务端口

## 📄 许可证

MIT License