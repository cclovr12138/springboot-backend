# springboot-backend

Spring Boot + JDK 21 + OAuth2 JWT Backend

## 功能

- 用户登录认证 (JWT)
- Token 刷新机制
- 角色权限控制 (RBAC)
- CORS 跨域支持

## 技术栈

- Spring Boot 3.3.0
- JDK 21
- Spring Security
- Spring Data JPA
- MySQL
- JWT (jjwt 0.12.5)
- Lombok
- Maven

## 快速开始

### 1. 确保 Maven 已安装

```bash
mvn --version
```

### 2. 创建数据库

```sql
CREATE DATABASE admin_db;
```

### 3. 配置数据库连接

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/admin_db?useSSL=false&serverTimezone=Asia/Shanghai
    username: your_username
    password: your_password
```

### 4. 运行项目

```bash
mvn spring-boot:run
```

或者编译后运行：

```bash
mvn clean package
java -jar target/springboot-backend-0.0.1-SNAPSHOT.jar
```

### 5. 验证服务

```bash
curl http://localhost:8080/api/public/health
```

## Maven 命令

```bash
mvn clean compile     # 编译
mvn clean package     # 打包
mvn spring-boot:run    # 运行
mvn clean test        # 测试
```

## API 接口

### 认证

- `POST /api/auth/login` - 用户登录
- `POST /api/auth/refresh` - 刷新 Token

### 用户管理 (需要认证)

- `GET /api/users` - 获取所有用户
- `GET /api/users/{id}` - 获取指定用户
- `GET /api/users/me` - 获取当前用户

### 公共接口

- `GET /api/public/health` - 健康检查

## 默认账号

- 用户名: admin
- 密码: admin123

## 项目结构

```
src/main/java/com/example/backend/
├── config/          # 配置类
├── controller/      # REST API 控制器
├── dto/             # 数据传输对象
├── entity/          # JPA 实体
├── exception/       # 异常处理
├── repository/      # 数据访问层
├── security/        # JWT 安全组件
└── service/        # 业务逻辑层
```

## 数据库表结构

项目启动时会自动创建以下表：

- `users` - 用户表
- `roles` - 角色表
- `permissions` - 权限表
- `user_roles` - 用户角色关联表
- `role_permissions` - 角色权限关联表
