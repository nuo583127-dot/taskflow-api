# 简历写法和面试讲解

## 简历项目描述

**TaskFlow 任务管理系统 | Java 后端个人项目**

技术栈：Java 17、Spring Boot、Spring Data JPA、H2、Validation

- 基于 Spring Boot 搭建任务管理后端，实现任务创建、查询、修改、删除和状态流转接口。
- 使用 Spring Data JPA 完成数据持久化，通过 Specification 实现关键字、状态、优先级组合筛选和分页查询。
- 使用 Bean Validation 做参数校验，并通过全局异常处理统一返回错误信息，提升接口可维护性。
- 使用 H2 内存数据库和初始化数据降低运行成本，后续可切换为 MySQL 并扩展登录鉴权、Redis 缓存等功能。

## 面试讲解顺序

1. 项目背景  
   这是一个任务管理后端项目，目标是练习 Java 后端常见的分层开发、接口设计、数据持久化和异常处理。

2. 项目分层  
   Controller 接收 HTTP 请求，Service 处理业务逻辑，Repository 负责数据库访问，DTO 用来隔离接口参数和数据库实体。

3. 核心功能  
   实现了任务 CRUD、分页查询、组合筛选、状态更新、参数校验和统一异常响应。

4. 技术亮点  
   使用 Specification 拼装动态查询条件；使用 Bean Validation 保证入参合法；使用全局异常处理让接口错误格式统一。

5. 可扩展方向  
   可以接入 MySQL 做真实持久化，加入 JWT 登录鉴权，用 Redis 缓存任务统计数据，再补充 Swagger 和 Docker 部署。

## 常见追问

**为什么要分 DTO 和 Entity？**  
Entity 对应数据库表，DTO 对应接口入参和出参。分开之后，数据库字段变化不会直接暴露给前端，接口也更稳定。

**为什么要用全局异常处理？**  
如果每个接口都手动 try-catch，代码会重复且返回格式不统一。全局异常处理可以集中处理校验错误、资源不存在、系统异常。

**分页查询怎么做的？**  
Controller 接收 page 和 size，Service 中创建 PageRequest，Repository 调用 findAll(spec, pageRequest)，最后把 Page 转成统一的 PageResponse。

**后续怎么接 MySQL？**  
把 application.yml 里的 datasource 改成 MySQL 地址、用户名和密码，引入 MySQL 驱动依赖，再根据需要调整 ddl-auto 策略。

**这个项目最值得优化哪里？**  
第一是加入登录鉴权，保证不同用户只能访问自己的任务。第二是加入接口文档和更多测试。第三是把 H2 替换为 MySQL 并补充部署配置。
