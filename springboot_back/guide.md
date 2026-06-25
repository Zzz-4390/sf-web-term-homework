# 校园失物招领管理系统 — 后端开发指南

> 本指南面向 Web 初学者，帮助你从零理解这个 Java 后端项目的工作原理。

---

## 目录

1. [项目概述](#1-项目概述)
2. [技术栈简介](#2-技术栈简介)
3. [项目结构总览](#3-项目结构总览)
4. [如何运行项目](#4-如何运行项目)
5. [核心概念详解](#5-核心概念详解)
   - 5.1 三层架构
   - 5.2 数据库（MySQL）
   - 5.3 认证与权限（JWT）
   - 5.4 请求处理流程
6. [数据库表说明](#6-数据库表说明)
7. [API 接口一览](#7-api-接口一览)
8. [常见问题](#8-常见问题)

---

## 1. 项目概述

这是**校园失物招领管理系统**的后端服务。前端页面（在 `vue_front` 文件夹里）负责"展示和交互"，后端负责"处理数据和存数据"。

简单说：前端是你看到的页面，后端是你看不到的"后台大脑"——它接收前端的请求，查询数据库，然后返回结果。

---

## 2. 技术栈简介

| 技术 | 版本 | 它是干什么的 |
|------|------|-------------|
| **Java** | JDK 21 | 编写后端代码的编程语言 |
| **Spring Boot** | 2.7.18 | Java 后端框架，帮你快速搭建 Web 服务 |
| **MyBatis** | 2.2.2 | 数据库操作框架，帮你用简单的方式写 SQL |
| **MySQL** | 8.0 | 数据库，所有数据存在这里 |
| **Druid** | 1.2.20 | 数据库连接池（管理数据库连接的"管家"） |
| **JWT（jjwt）** | 0.9.1 | 用户登录凭证，类似"临时通行证" |
| **Maven** | - | 项目构建工具，管理依赖和编译 |
| **阿里云 OSS** | 3.18.4 | 图片存储服务，上传的图片存在阿里云上 |
| **Lombok** | - | 简化代码的插件，少写 getter/setter |

> **💡 初学者理解**：如果把后端比作一家餐厅，Spring Boot 是餐厅的管理体系，MyBatis 是厨师（操作食材/数据），MySQL 是冰箱（存放食材/数据），JWT 是会员卡。

---

## 3. 项目结构总览

```
springboot_back/
├── pom.xml                      # Maven 配置文件（依赖、插件）
├── start.bat                    # Windows 一键启动脚本
├── sql/
│   └── init.sql                 # ★ 数据库初始化脚本（建表+初始数据）
│
├── src/
│   ├── main/
│   │   ├── java/com/campus/lostfound/
│   │   │   ├── CampusLostFoundApplication.java  # ★ 入口文件，main函数在这里
│   │   │   │
│   │   │   ├── common/          # 公共类
│   │   │   │   ├── Result.java       # 统一的 API 返回格式
│   │   │   │   ├── ResultCode.java   # 返回状态码定义
│   │   │   │   └── PageResult.java   # 分页结果封装
│   │   │   │
│   │   │   ├── config/          # ★ 配置类
│   │   │   │   ├── CorsConfig.java   # 跨域配置（允许前端访问）
│   │   │   │   └── WebMvcConfig.java # 拦截器注册
│   │   │   │
│   │   │   ├── controller/      # ★ 控制器层（接收前端请求）
│   │   │   ├── entity/          # ★ 实体类（对应数据库表）
│   │   │   ├── exception/       # 异常处理
│   │   │   ├── interceptor/     # ★ JWT 拦截器（校验登录）
│   │   │   ├── mapper/          # ★ Mapper 接口（定义数据库操作）
│   │   │   ├── service/         # ★ ★ 业务逻辑层
│   │   │   │   ├── xxxService.java         # 接口
│   │   │   │   └── impl/xxxServiceImpl.java # 实现类
│   │   │   └── util/            # 工具类
│   │   │       └── JwtUtil.java           # JWT 生成和验证
│   │   │
│   │   └── resources/
│   │       ├── application.yml  # ★ 配置文件（数据库、端口等）
│   │       └── mapper/          # ★ MyBatis SQL 映射文件（写 SQL 的地方）
│   │
│   └── test/                    # 单元测试
│
└── target/                      # Maven 编译后的文件
```

### 重要文件快速定位

| 文件 | 用途 |
|------|------|
| `CampusLostFoundApplication.java` | 项目入口，运行 main 方法即可启动 |
| `application.yml` | 配置数据库连接、JWT 密钥、文件上传限制等 |
| `sql/init.sql` | 首次部署时执行，创建表并插入初始数据 |
| `start.bat` | Windows 下一键启动 |

---

## 4. 如何运行项目

### 4.1 环境要求

| 软件 | 版本要求 | 用途 |
|------|---------|------|
| JDK | 21 | 运行 Java 代码 |
| Maven | 3.6+ | 项目构建（有 IDEA 可自带的） |
| MySQL | 8.0 | 数据库 |

### 4.2 步骤一：创建数据库

打开 MySQL 命令行或客户端（如 Navicat），执行：

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS campus_lost_found
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

-- 使用该数据库
USE campus_lost_found;

-- 执行初始化脚本（导入表结构和初始数据）
-- 方法1：在 MySQL 客户端中执行 sql/init.sql 里的全部 SQL
-- 方法2：命令行执行：mysql -u root -p campus_lost_found < sql/init.sql
```

### 4.3 步骤二：修改配置

打开 `src/main/resources/application.yml`，检查以下配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_lost_found?...
    username: root              # 改成你的 MySQL 用户名
    password: ${DB_PASSWORD:}   # 改成你的 MySQL 密码，建议使用环境变量
```

### 4.4 步骤三：启动项目

**方式一：双击 start.bat（Windows 推荐）**

**方式二：命令行启动**

```bash
cd springboot_back
mvn spring-boot:run
```

**方式三：IDEA 中启动**

用 IntelliJ IDEA 打开项目，找到 `CampusLostFoundApplication.java`，点击绿色的运行按钮。

启动成功后，终端会看到类似 `Tomcat started on port(s): 8080` 的提示。

### 4.5 验证启动

访问 `http://localhost:8080/api/categories`，如果返回 JSON 数据，说明启动成功。

---

## 5. 核心概念详解

### 5.1 三层架构

这是本项目的核心架构模式，前端请求的完整处理路径：

```
前端请求（浏览器/Axios）
    ↓
Controller 层（控制器）
  → 接收请求、解析参数
  → 调用 Service 层
  → 返回 JSON 给前端
    ↓
Service 层（业务逻辑）
  → 处理业务规则（如：发布频率限制）
  → 调用 Mapper 层
  → 事务管理（@Transactional）
    ↓
Mapper 层（数据访问）
  → 执行 SQL 语句
  → 操作数据库
    ↓
MySQL 数据库
```

**打个比方**：
- **Controller** = 餐厅前台服务员（接单、传菜）
- **Service** = 后厨厨师长（决定怎么做菜、把控质量）
- **Mapper** = 切菜师傅（具体操作食材）

**各层的详细内容：**

| 层次 | 对应的包 | 做了什么 |
|------|---------|---------|
| **Controller** | `controller/` | 定义 API 地址（如 `GET /api/items`），解析请求参数，调用 Service，返回结果 |
| **Service** | `service/` + `service/impl/` | 写业务逻辑（比如发布物品前检查用户是否频繁发布），调用 Mapper |
| **Mapper** | `mapper/` | 定义 Java 方法（如 `findById()`），对应 `resources/mapper/` 下的 XML 文件中的 SQL 语句 |

### 5.2 数据库（MySQL）

项目使用 MySQL 数据库，库名为 `campus_lost_found`，包含以下表：

| 表名 | 存储内容 | 对应实体类 |
|------|---------|-----------|
| `sys_user` | 用户（学生、管理员） | `SysUser.java` |
| `sys_role` | 角色（STUDENT、ADMIN） | `SysRole.java` |
| `sys_user_role` | 用户-角色关联 | `SysUserRole.java` |
| `item_category` | 物品分类 | `ItemCategory.java` |
| `campus_location` | 校园地点 | `CampusLocation.java` |
| `lost_found_item` | 失物/拾物信息 | `LostFoundItem.java` |
| `item_image` | 物品图片 | `ItemImage.java` |
| `claim_application` | 认领申请 | `ClaimApplication.java` |
| `item_status_log` | 物品状态变更记录 | `ItemStatusLog.java` |
| `system_notice` | 系统通知 | `SystemNotice.java` |

### 5.3 认证与权限（JWT）

**JWT 是什么？**
JWT（JSON Web Token）是一种"令牌"，用户登录成功后，后端会生成一个加密的字符串（token）返回给前端。前端每次请求时带上这个 token，后端就能知道"你是谁"。

**认证流程：**

```
1. 用户输入账号密码 → POST /api/auth/login
2. 后端验证密码正确 → 生成 JWT token（包含 userId 和角色）
3. 前端保存 token（存在浏览器的 localStorage）
4. 后续每次请求 → 前端在请求头加上 Authorization: Bearer <token>
5. JWT 拦截器（JwtInterceptor）拦截每个请求 → 验证 token 是否有效
6. 验证通过 → 把用户信息放到 request 中 → Controller 可以获取
7. 验证失败 → 返回 401 错误
```

**本项目的角色系统：**

| 角色代码 | 角色名称 | 权限 |
|---------|---------|------|
| `STUDENT` | 普通用户 | 发布物品、提交认领、查看物品 |
| `ADMIN` | 管理员 | 用户管理、认领审核、物品管理 |

**管理员权限校验方式**：在 Controller 的方法中，从 `request.getAttribute("roles")` 获取当前用户的角色字符串，检查是否包含 `"ADMIN"`。

### 5.4 请求处理流程

以一个完整的请求为例——"用户发布物品"：

```
1. 前端点击"发布"按钮
    → POST /api/items 请求发送到后端

2. JwtInterceptor（拦截器）
    → 检查是否是公开接口（GET /api/items/** 是公开的，POST 不是）
    → 从请求头提取 Bearer token
    → 验证 token 有效 → 把 userId 和 roles 放入 request
    → 继续执行

3. ItemController（控制器）
    → @PostMapping("/")
    → 从 request 获取 userId
    → 调用 itemService.publishItem(userId, requestBody)

4. ItemServiceImpl（业务逻辑层）
    → 检查：用户 10 分钟内是否已发布过？→ 防刷屏
    → 检查：是否有重复物品？→ 防重复发布
    → 生成物品编号
    → 调用 itemMapper.insert(item) 插入数据库
    → 如果有图片，调用 itemMapper.insertImage(...) 插入图片

5. ItemMapper.xml（SQL 映射）
    → 执行 INSERT INTO lost_found_item ... SQL 语句

6. MySQL 数据库
    → 数据写入成功

7. 返回结果
    ← Controller 返回 Result.success(item) → 前端收到"发布成功"提示
```

---

## 6. 数据库表说明

### 核心表：lost_found_item（失物/拾物表）

| 字段 | 说明 | 示例值 |
|------|------|--------|
| id | 唯一编号 | 1 |
| item_no | 物品编号（自动生成） | LF202501010001 |
| title | 标题 | 蓝色水杯 |
| item_type | 类型（1=丢失，2=捡到） | 1 |
| category_id | 分类 ID（关联 item_category） | 3 |
| location_id | 地点 ID（关联 campus_location） | 2 |
| owner_id | 发布人 ID（关联 sys_user） | 1 |
| status | 状态（1待认领/2审核中/3已认领/4已过期/5已下架） | 1 |
| expire_time | 过期时间 | 2025-02-01 00:00:00 |
| view_count | 浏览次数 | 128 |

### 关键业务表：claim_application（认领申请表）

| 字段 | 说明 | 示例值 |
|------|------|--------|
| status | 状态（1待审核/2已通过/3已拒绝/4已取消） | 1 |
| proof_desc | 认领凭证描述 | 这是我的蓝色水杯，杯底有我的名字贴纸 |

### 状态流转表：item_status_log（物品状态变更日志）

| 字段 | 说明 |
|------|------|
| item_id | 物品 ID |
| from_status | 变更前状态 |
| to_status | 变更后状态 |
| operator_id | 操作人 |
| reason | 变更原因 |

---

## 7. API 接口一览

### 公开接口（无需登录）

| 方法 | 地址 | 说明 |
|------|------|------|
| POST | `/api/auth/login` | 登录 |
| POST | `/api/auth/register` | 注册 |
| GET | `/api/items` | 分页查询物品列表 |
| GET | `/api/items/{id}` | 获取物品详情 |
| GET | `/api/categories` | 获取分类列表 |
| GET | `/api/locations` | 获取地点列表 |
| POST | `/api/files/upload` | 上传图片 |
| GET | `/api/dashboard/summary` | 首页统计 |
| GET | `/api/dashboard/latest-items` | 最新物品 |

### 需登录接口（普通用户）

| 方法 | 地址 | 说明 |
|------|------|------|
| POST | `/api/items` | 发布物品 |
| PUT | `/api/items/{id}` | 修改物品 |
| PUT | `/api/items/{id}/offline` | 下架物品 |
| POST | `/api/items/{id}/claims` | 提交认领 |
| PUT | `/api/claims/{id}/cancel` | 取消认领 |
| GET | `/api/claims/my` | 我的认领列表 |
| GET | `/api/notices/my` | 我的通知 |
| PUT | `/api/notices/{id}/read` | 标记通知已读 |
| PUT | `/api/auth/password` | 修改密码 |
| GET | `/api/auth/me` | 获取当前用户信息 |

### 管理员接口

| 方法 | 地址 | 说明 |
|------|------|------|
| GET | `/api/admin/users` | 用户列表 |
| POST | `/api/admin/users` | 新增用户 |
| PUT | `/api/admin/users/{id}/status` | 修改用户状态 |
| PUT | `/api/admin/users/{id}/roles` | 分配角色 |
| GET | `/api/admin/claims` | 认领审核列表 |
| PUT | `/api/admin/claims/{id}/approve` | 审核通过 |
| PUT | `/api/admin/claims/{id}/reject` | 审核拒绝 |

---

## 8. 常见问题

**Q: 启动报错 "Port 8080 is already in use"？**
A: 8080 端口被占用了。关闭占用端口的程序，或在 `application.yml` 中把 `server.port` 改为其他端口（如 8081）。

**Q: 启动报错 "Unknown database 'campus_lost_found'"？**
A: 还没有创建数据库。执行 `CREATE DATABASE campus_lost_found;` 后再启动。

**Q: 启动报错 "Access denied for user 'root'@'localhost'"？**
A: MySQL 密码不对。检查 `application.yml` 中的 `spring.datasource.password` 是否填写正确。

**Q: 登录提示 "用户名或密码错误"？**
A: 初始账号密码见 `sql/init.sql` 的末尾部分，默认密码是 `123456`。

**Q: 前端能打开但数据加载不出来？**
A: 先确认后端是否真的启动成功了（看终端日志有没有报错），再检查 `application.yml` 的数据库配置是否正确。

**Q: 我想加一个新功能，应该从哪开始？**
A: 推荐顺序：① 数据库加表/字段 → ② `sql/init.sql` 加建表语句 → ③ 创建 Entity 实体类 → ④ 创建 Mapper 接口 + XML → ⑤ 创建 Service 接口 + 实现 → ⑥ 创建 Controller → ⑦ 重启测试

**Q: Controller、Service、Mapper 三个层之间怎么互相调用？**
A: 通过依赖注入。比如 Controller 里写 `@Autowired private ItemService itemService;`，Spring 会自动把实现类注入进来。

---

> 💡 **最后的话**：作为初学者，不需要理解每一行代码。建议先看懂"三层架构"的概念，然后找一个简单的功能（比如"获取分类列表"），从 Controller 跟踪到 Mapper，理解一次完整的请求流程，你就入门了！
