# Spring Boot AI 聊天应用

基于 Spring Boot 3.2 + Spring AI + Ollama 的智能聊天应用，支持用户认证、AI 对话等功能。

## 🚀 技术栈

### 后端
- **Spring Boot 3.2.0** - 核心框架
- **Spring AI 1.0.0-M6** - AI 集成框架
- **Ollama** - 本地大语言模型服务
- **MyBatis-Plus 3.5.5** - ORM 框架
- **MySQL 8.0+** - 数据库
- **Lombok** - 简化代码

### 前端（独立项目）
- Vue 3
- Element Plus
- Vue Router

## 📋 功能特性

### ✅ 已实现功能

1. **用户认证系统**
   - 用户注册
   - 用户登录
   - Token 验证
   - 退出登录
   - Bearer Token 认证拦截

2. **AI 聊天功能**
   - 基于 Ollama 的 AI 对话
   - 支持多种模型（qwen7b-chat、llama3 等）
   - 远程 Ollama 服务连接

3. **统一响应格式**
   - 普通响应：`Result<T>`
   - 分页响应：`PageResult<T>`
   - 统一的错误处理

4. **安全保护**
   - Token 拦截器
   - 密码 MD5 加密
   - 接口访问控制

## 🏗️ 项目结构

```
src/main/java/com/example/springbootai/
├── common/                 # 通用类
│   ├── Result.java        # 统一响应类
│   ├── PageResult.java    # 分页响应类
│   └── PageRequest.java   # 分页请求类
├── config/                # 配置类
│   ├── ChatConfig.java    # AI 聊天配置
│   ├── MyMetaObjectHandler.java  # MyBatis-Plus 自动填充
│   └── WebMvcConfig.java  # Web 配置（拦截器）
├── controller/            # 控制器
│   ├── AuthController.java     # 认证接口
│   └── ChatController.java     # 聊天接口
├── dto/                   # 数据传输对象
│   ├── LoginRequest.java
│   ├── LoginResponse.java
│   └── RegisterRequest.java
├── entity/                # 实体类
│   ├── User.java
│   └── UserToken.java
├── interceptor/           # 拦截器
│   └── AuthInterceptor.java    # 认证拦截器
├── mapper/                # Mapper 接口
│   ├── UserMapper.java
│   └── UserTokenMapper.java
├── service/               # 服务层
│   └── AuthService.java   # 认证服务
└── SpringBootAiChatApplication.java  # 启动类
```

## 🛠️ 环境要求

- **JDK**: 17+
- **Maven**: 3.6+
- **MySQL**: 8.0+
- **Ollama**: 已安装并运行
- **Node.js**: 16+（前端开发）

## 📦 快速开始

### 1. 数据库准备

```sql
-- 创建数据库
CREATE DATABASE aichat DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE aichat;

-- 执行建表 SQL（sql/user.sql）
```

### 2. 配置 Ollama

确保 Ollama 服务正在运行，并已拉取所需模型：

```bash
# 拉取模型
ollama pull qwen7b-chat:latest

# 或
ollama pull llama3
```

### 3. 修改配置文件

编辑 `src/main/resources/application.properties`：

```properties
# Ollama 配置
spring.ai.ollama.base-url=http://192.168.0.100:11434
spring.ai.ollama.model=qwen7b-chat:latest

# MySQL 配置
spring.datasource.url=jdbc:mysql://localhost:3306/aichat?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 4. 启动应用

```bash
# Maven 编译
mvn clean package

# 运行应用
mvn spring-boot:run

# 或直接运行 JAR
java -jar target/spring-boot-ai-chat-0.0.1-SNAPSHOT.jar
```

应用将在 `http://localhost:8080` 启动。

## 🔌 API 接口

### 认证接口

#### 1. 用户注册
```http
POST /auth/register
Content-Type: application/json

{
  "username": "test",
  "password": "123456",
  "email": "test@example.com",
  "nickname": "测试用户"
}
```

#### 2. 用户登录
```http
POST /auth/login
Content-Type: application/json

{
  "username": "test",
  "password": "123456"
}

# 响应
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "28bcefff9ed94076b7e5d25b79454573",
    "userId": 1,
    "username": "test",
    "nickname": "测试用户"
  }
}
```

#### 3. 验证 Token
```http
GET /auth/validate
Authorization: Bearer {token}
```

#### 4. 退出登录
```http
POST /auth/logout
Authorization: Bearer {token}
```

### 聊天接口

#### AI 对话
```http
POST /chat
Authorization: Bearer {token}
Content-Type: application/json

{
  "message": "你好，请介绍一下自己"
}

# 响应
{
  "code": 200,
  "message": "success",
  "data": {
    "response": "你好！我是一个AI助手..."
  }
}
```

## 🔐 认证说明

### Token 机制
- 登录成功后返回 Token
- Token 有效期：7 天
- 所有需要认证的接口必须在请求头中携带 Token
- Token 格式：`Bearer {token}`

### 受保护的接口
- `/chat` - 聊天接口
- `/auth/validate` - 验证 Token
- `/auth/logout` - 退出登录

### 公开的接口
- `/auth/register` - 注册
- `/auth/login` - 登录

## 📊 数据库设计

### sys_user（用户表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 用户ID（主键） |
| username | VARCHAR(50) | 用户名（唯一） |
| password | VARCHAR(100) | 密码（MD5加密） |
| email | VARCHAR(100) | 邮箱（唯一） |
| phone | VARCHAR(20) | 手机号 |
| nickname | VARCHAR(50) | 昵称 |
| status | TINYINT | 状态（0-禁用，1-正常） |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### sys_user_token（Token表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | ID（主键） |
| user_id | BIGINT | 用户ID |
| token | VARCHAR(100) | Token（唯一） |
| expire_time | DATETIME | 过期时间 |
| create_time | DATETIME | 创建时间 |

## 🎯 开发指南

### 添加新接口

1. 创建 DTO 类（如需要）
2. 在 Service 层实现业务逻辑
3. 在 Controller 层添加接口
4. 如需认证保护，确保路径不在排除列表中

### 统一响应格式

```java
// 成功响应
return Result.success(data);

// 失败响应
return Result.error("错误信息");

// 分页响应
return PageResult.success(list, total, pageNum, pageSize);
```

### 获取当前用户ID

```java
@PostMapping("/example")
public Result<?> example(HttpServletRequest request) {
    Long userId = (Long) request.getAttribute("userId");
    // 使用 userId
}
```

## ⚙️ 配置说明

### 主要配置项

```properties
# Ollama 服务地址
spring.ai.ollama.base-url=http://192.168.0.100:11434

# 使用的模型
spring.ai.ollama.model=qwen7b-chat:latest

# 数据库连接
spring.datasource.url=jdbc:mysql://localhost:3306/aichat
spring.datasource.username=root
spring.datasource.password=root

# MyBatis-Plus 日志
mybatis-plus.configuration.log-impl=org.apache.ibatis.logging.stdout.StdOutImpl
```

## 🐛 常见问题

### 1. 数据库连接失败
- 检查 MySQL 服务是否启动
- 确认数据库 `aichat` 已创建
- 验证用户名和密码是否正确
- 检查 `allowPublicKeyRetrieval=true` 参数

### 2. Ollama 连接失败
- 确认 Ollama 服务正在运行
- 检查 `base-url` 配置是否正确
- 确认防火墙允许访问
- 验证模型已拉取：`ollama list`

### 3. Token 验证失败
- 检查请求头格式：`Authorization: Bearer {token}`
- 确认 Token 未过期
- 查看后端日志排查问题

## 📝 更新日志

### v0.0.1-SNAPSHOT
- ✅ 用户注册/登录功能
- ✅ Token 认证机制
- ✅ AI 聊天功能
- ✅ 统一响应格式
- ✅ 认证拦截器
- ✅ MyBatis-Plus 集成

## 📄 许可证

本项目仅供学习参考使用。

## 👥 贡献

欢迎提交 Issue 和 Pull Request！

---

**注意**: 使用前请确保 Ollama 服务已正确配置并运行。
