# 邮件系统（Email System）

一个基于 Spring Boot + Vue 的企业内部邮件系统，支持邮件收发、草稿箱、回收站、附件上传、群组群发、用户审批与组织架构管理等功能。

---

## 一、项目简介

本项目是一个前后端分离的企业内部邮件系统，模拟真实邮箱的使用体验，提供收件箱、发件箱、草稿箱、回收站等完整邮箱功能，同时支持富文本编辑、附件上传、群组群发、用户注册审批、组织架构树等企业级特性。

### 项目结构

```
email-system/
├── email-server/          # 后端服务（Spring Boot）
│   └── src/main/java/com/email/
│       ├── controller/    # 控制器层（用户/邮件/群组/文件）
│       ├── service/       # 业务逻辑层
│       ├── mapper/        # MyBatis Plus 数据访问层
│       ├── entity/        # 数据库实体
│       ├── dto/           # 数据传输对象
│       ├── config/        # 配置类（CORS 等）
│       └── EmailApplication.java
├── email-web/             # 前端项目（Vue 2）
│   └── src/
│       ├── views/         # 页面（登录/收件箱/发件箱/回收站/群组/用户管理等）
│       ├── api/           # 接口封装
│       ├── router/        # 路由
│       └── store/         # Vuex 状态管理
└── email.sql              # 数据库初始化脚本
```

---

## 二、技术架构

### 后端（email-server）

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 1.8 | 运行环境 |
| Spring Boot | 2.7.18 | 基础框架 |
| MyBatis Plus | 3.5.3.1 | ORM 框架 |
| MySQL | 8.0.33 | 数据库 |
| Spring Security Crypto | - | BCrypt 密码加密 |
| Lombok | - | 简化代码 |

### 前端（email-web）

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 2.7.14 | 前端框架 |
| Vue Router | 3.6.5 | 路由管理 |
| Vuex | 3.6.2 | 状态管理 |
| Element UI | 2.15.14 | UI 组件库 |
| Axios | 0.27.2 | HTTP 请求 |
| WangEditor | 5.1.23 | 富文本编辑器 |

---

## 三、功能说明

### 1. 用户认证与权限

- **注册 / 登录**：用户名密码登录，密码采用 BCrypt 加密存储
- **审批机制**：新注册用户默认 `status=0`（未审批），需管理员审批通过后方可登录
- **角色体系**：普通用户（0）、管理员（1）
- **组织架构**：树形部门结构，用户可挂载到指定部门
- **管理员功能**：用户审批、部门调整、角色分配、密码重置、删除用户

### 2. 邮件收发

- **发送邮件**：支持富文本内容（WangEditor）、多收件人、附件
- **收件箱**：查看收到的邮件，支持已读/未读标记
- **发件箱**：查看已发送的邮件
- **草稿箱**：保存未发送的草稿邮件
- **回收站**：发件人/收件人独立的回收站

### 3. 邮件操作

- **标记已读**：收件人阅读后标记为已读
- **移动到回收站**：发件人和收件人可分别将邮件移入各自的回收站
- **从回收站恢复**：恢复误删邮件
- **彻底删除**：从回收站永久删除邮件
- **邮件转发**：将收到的邮件转发给其他用户

### 4. 附件管理

- 支持邮件附件上传
- 附件以 JSON 格式存储路径列表
- 支持单邮件多附件
- 上传大小限制：单文件 50MB

### 5. 群组群发

- **创建群组**：指定群组名称、描述、成员
- **编辑群组**：修改群组信息和成员
- **群成员管理**：查看、添加、移除成员
- **删除群组**：解散群组
- **群发邮件**：向群组所有成员批量发送邮件

---

## 四、数据库设计

数据库名：`email_system`（utf8mb4），共 6 张核心表：

| 表名 | 说明 |
|------|------|
| `sys_department` | 机构/部门表（树形结构） |
| `sys_user` | 用户表（含角色、审批状态、所属部门） |
| `email` | 邮件表（发件人维度） |
| `email_recipient` | 邮件接收者表（收件人维度） |
| `group_info` | 群组表 |
| `group_member` | 群组成员表 |

### 关键字段说明

- `sys_user.role`：0=普通用户，1=管理员
- `sys_user.status`：0=未审批，1=已审批
- `email.sender_status`：0=发件箱，1=回收箱（发件人维度）
- `email.is_draft`：0=已发送，1=草稿
- `email_recipient.recipient_status`：0=收件箱，1=回收箱（收件人维度）
- `email_recipient.is_read`：0=未读，1=已读
- 所有表均包含 `deleted` 字段，采用 MyBatis Plus 逻辑删除

### 设计亮点

邮件采用"发件人表 + 接收者表"分离设计：
- `email` 表存储邮件主体，由发件人持有
- `email_recipient` 表存储每个收件人的独立状态（已读/回收站）
- 发件人删除邮件不影响收件人查看，反之亦然

---

## 五、环境要求与部署

### 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+
- Node.js 14+（前端构建）

### 后端启动

1. 初始化数据库：
   ```bash
   mysql -u root -p < email.sql
   ```
2. 修改 `email-server/src/main/resources/application.yml` 中的数据库连接和附件路径：
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/email_system?...
       username: root
       password: 123456

   email:
     attachment:
       path: D:\uploads\email-attachments\
   ```
3. 启动后端：
   ```bash
   cd email-server
   mvn spring-boot:run
   ```
   服务端口：`8081`，Context Path：`/email-system`

### 前端启动

1. 安装依赖：
   ```bash
   cd email-web
   npm install
   ```
2. 启动开发服务：
   ```bash
   npm run serve
   ```
3. 生产构建：
   ```bash
   npm run build
   ```

### 默认账号

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| admin | 123456 | 管理员 | 已审批，可直接登录 |

> 普通用户需注册后由管理员审批通过才能登录。

---

## 六、核心模块说明

### 后端模块

| 模块 | 说明 |
|------|------|
| `UserController` | 登录、注册、组织架构、用户审批管理 |
| `EmailController` | 邮件收发、已读标记、回收站、转发 |
| `GroupController` | 群组增删改查、成员管理 |
| `FileController` | 附件上传 |
| `EmailService` | 邮件业务逻辑（发送、收件箱、发件箱、回收站、转发） |
| `UserService` | 用户业务逻辑（登录、注册、审批、角色） |
| `GroupService` | 群组业务逻辑 |

### 前端模块

| 模块 | 说明 |
|------|------|
| `Login.vue` | 登录页 |
| `Register.vue` | 注册页 |
| `Inbox.vue` | 收件箱 |
| `Outbox.vue` | 发件箱 |
| `Trash.vue` | 回收站 |
| `Groups.vue` | 群组管理 |
| `ApproveUsers.vue` | 用户审批 |
| `UserManagement.vue` | 用户管理 |

---

## 七、接口说明

后端接口统一前缀：`/email-system/api`

### 用户接口

| 接口 | 说明 |
|------|------|
| `POST /login` | 登录 |
| `POST /register` | 注册 |
| `GET /org/tree` | 组织架构树 |
| `GET /user/all` | 所有用户列表 |
| `GET /user/unapproved` | 未审批用户 |
| `GET /user/approved` | 已审批用户 |
| `POST /user/approve` | 审批通过用户 |
| `POST /user/updateDepartment` | 调整用户部门 |
| `POST /user/setRole` | 设置角色 |
| `POST /user/resetPassword` | 重置密码 |
| `POST /user/delete` | 删除用户 |

### 邮件接口

| 接口 | 说明 |
|------|------|
| `POST /email/send` | 发送邮件 |
| `GET /email/outbox` | 发件箱列表 |
| `GET /email/inbox` | 收件箱列表 |
| `GET /email/detail` | 邮件详情 |
| `POST /email/markRead` | 标记已读 |
| `POST /email/moveToSenderTrash` | 发件人移入回收站 |
| `POST /email/moveToRecipientTrash` | 收件人移入回收站 |
| `POST /email/restoreFromSenderTrash` | 发件人恢复 |
| `POST /email/restoreFromRecipientTrash` | 收件人恢复 |
| `POST /email/permanentlyDeleteSender` | 发件人彻底删除 |
| `POST /email/permanentlyDeleteRecipient` | 收件人彻底删除 |
| `POST /email/forward` | 转发邮件 |

### 群组接口

| 接口 | 说明 |
|------|------|
| `GET /group/list` | 我的群组 |
| `POST /group/create` | 创建群组 |
| `POST /group/update` | 编辑群组 |
| `GET /group/members` | 群成员列表 |
| `POST /group/delete` | 删除群组 |

---

## 八、注意事项

1. 后端默认附件存储路径为 `D:\uploads\email-attachments\`，可在 `application.yml` 的 `email.attachment.path` 修改。
2. 附件上传限制：单文件 50MB，总请求 100MB，可通过 `spring.servlet.multipart` 配置调整。
3. 新注册用户需管理员审批（`status=1`）后方可登录。
4. 密码统一使用 BCrypt 加密，SQL 中已内置 admin 账号的 BCrypt 哈希值（密码 123456）。
5. 邮件采用逻辑删除，回收站中的邮件彻底删除才是真正删除。
