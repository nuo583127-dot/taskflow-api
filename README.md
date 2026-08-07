# TaskFlow

一个带登录、用户隔离、Swagger 文档和网页工作台的 Java 任务管理项目。

## 技术栈
- Java 17
- Spring Boot 3.3.5
- Spring Web / Spring Security
- Spring Data JPA
- JWT + BCrypt
- MySQL 8.4（生产/开发 profile）
- H2（默认零配置运行和测试）
- Springdoc OpenAPI
- 原生 HTML / CSS / JavaScript 前端

## 功能
- 注册、登录、JWT 鉴权
- 每个用户只能访问自己的任务
- 任务创建、查询、修改、删除
- 快速切换任务状态
- 按关键字、状态、优先级筛选
- 分页查询
- 参数校验和统一异常返回
- Swagger UI 接口文档
- 启动自动初始化演示账号和示例任务
- Spring Boot 内置网页工作台

## 启动方式

### 直接运行（默认 H2）

```bash
mvn spring-boot:run
```

然后打开：

- 网页工作台：`http://localhost:8080`
- Swagger UI：`http://localhost:8080/swagger-ui.html`
- OpenAPI JSON：`http://localhost:8080/v3/api-docs`
- H2 控制台：`http://localhost:8080/h2-console`

演示账号：

```text
用户名：demo
密码：demo123
```

### 使用 MySQL

项目提供了 `docker-compose.yml`，有 Docker 时可以直接启动 MySQL：

```bash
docker compose up -d
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

默认连接信息：

```text
数据库：taskflow
用户名：root
密码：root
地址：localhost:3306
```

也可以通过环境变量覆盖：

```text
DB_URL=jdbc:mysql://localhost:3306/taskflow
DB_USERNAME=root
DB_PASSWORD=你的密码
JWT_SECRET=至少 32 个字符的随机字符串
```

## 主要接口

### 注册

`POST /api/auth/register`

```json
{
  "username": "alice",
  "displayName": "Alice",
  "password": "password123"
}
```

### 登录

`POST /api/auth/login`

登录响应里的 `token` 用作后续请求的 Bearer Token：

```text
Authorization: Bearer <token>
```

### 查询当前用户

`GET /api/auth/me`

### 查询任务

`GET /api/tasks?keyword=spring&status=TODO&priority=HIGH&page=0&size=10`

### 创建任务

`POST /api/tasks`

```json
{
  "title": "学习 Spring Boot",
  "description": "完成 CRUD 和分页功能",
  "status": "TODO",
  "priority": "HIGH",
  "dueDate": "2026-08-31"
}
```

### 修改、状态更新和删除

- `PUT /api/tasks/{id}`
- `PATCH /api/tasks/{id}/status`
- `DELETE /api/tasks/{id}`

## 面试可讲点

- `controller / service / repository / dto / security` 分层设计
- JWT 无状态鉴权和 BCrypt 密码存储
- 任务通过 `owner_id` 实现用户数据隔离
- JPA Specification 动态查询
- Bean Validation 参数校验
- 全局异常处理和统一错误格式
- H2 / MySQL profile 切换
- Swagger/OpenAPI 接口文档
