-- ============================================
-- 邮件系统数据库设计
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `email_system` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `email_system`;

-- ----------------------------
-- 表：sys_department  机构/部门表
-- ----------------------------
DROP TABLE IF EXISTS `sys_department`;
CREATE TABLE `sys_department` (
  `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '部门ID',
  `name`        VARCHAR(100)  NOT NULL              COMMENT '部门名称',
  `parent_id`   BIGINT        DEFAULT NULL          COMMENT '上级部门ID，NULL表示根部门',
  `sort_order`  INT           DEFAULT 0             COMMENT '排序号',
  `create_time` DATETIME      DEFAULT NULL          COMMENT '创建时间',
  `deleted`     TINYINT       DEFAULT 0             COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='机构/部门表';

-- 初始化默认部门
INSERT INTO `sys_department` (`id`, `name`, `parent_id`, `sort_order`, `create_time`) VALUES
(1, '总公司', NULL, 0, NOW()),
(2, '技术部', 1, 1, NOW()),
(3, '产品部', 1, 2, NOW()),
(4, '人事部', 1, 3, NOW()),
(5, '前端组', 2, 1, NOW()),
(6, '后端组', 2, 2, NOW());

-- ----------------------------
-- 表：sys_user  用户表
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id`             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username`       VARCHAR(50)   NOT NULL              COMMENT '用户名',
  `password`       VARCHAR(200)  NOT NULL              COMMENT '密码（BCrypt加密）',
  `nickname`       VARCHAR(50)   DEFAULT NULL          COMMENT '昵称',
  `email`          VARCHAR(100)  DEFAULT NULL          COMMENT '邮箱地址',
  `phone`          VARCHAR(20)   DEFAULT NULL          COMMENT '手机号',
  `department_id`  BIGINT        DEFAULT NULL          COMMENT '所属部门ID',
  `role`           TINYINT       DEFAULT 0             COMMENT '角色：0-普通用户，1-管理员',
  `status`         TINYINT       DEFAULT 0             COMMENT '审批状态：0-未审批，1-已审批',
  `create_time`    DATETIME      DEFAULT NULL          COMMENT '创建时间',
  `deleted`        TINYINT       DEFAULT 0             COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_department_id` (`department_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 初始化管理员账号 admin / 123456
-- 密码为 BCrypt 加密后的 "123456"，哈希值：$2a$10$yY6Vx3gVHEZQs6KyxQVEGerVOEo.dFcH7fFkNhJ6QT1CNjTuErNzq
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `department_id`, `role`, `status`, `create_time`) VALUES
(1, 'admin', '$2a$10$yY6Vx3gVHEZQs6KyxQVEGerVOEo.dFcH7fFkNhJ6QT1CNjTuErNzq', '系统管理员', 1, 1, 1, NOW());

-- ----------------------------
-- 表：email  邮件表
-- ----------------------------
DROP TABLE IF EXISTS `email`;
CREATE TABLE `email` (
  `id`            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '邮件ID',
  `sender_id`     BIGINT        NOT NULL              COMMENT '发件人ID',
  `subject`       VARCHAR(200)  NOT NULL              COMMENT '邮件主题',
  `content`       LONGTEXT                            COMMENT '邮件内容（富文本）',
  `attachments`   TEXT                                COMMENT '附件路径列表（JSON格式）',
  `sender_status` TINYINT       DEFAULT 0             COMMENT '发件人状态：0-发件箱，1-回收箱',
  `is_draft`      TINYINT       DEFAULT 0             COMMENT '是否草稿：0-已发送，1-草稿',
  `create_time`   DATETIME      DEFAULT NULL          COMMENT '发送时间',
  `deleted`       TINYINT       DEFAULT 0             COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_sender_id` (`sender_id`),
  KEY `idx_sender_status` (`sender_id`, `sender_status`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='邮件表';

-- ----------------------------
-- 表：email_recipient  邮件接收者表
-- ----------------------------
DROP TABLE IF EXISTS `email_recipient`;
CREATE TABLE `email_recipient` (
  `id`                BIGINT   NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `email_id`          BIGINT   NOT NULL                COMMENT '邮件ID',
  `recipient_id`      BIGINT   NOT NULL                COMMENT '接收者用户ID',
  `recipient_status`  TINYINT  DEFAULT 0               COMMENT '接收者状态：0-收件箱，1-回收箱',
  `is_read`           TINYINT  DEFAULT 0               COMMENT '是否已读：0-未读，1-已读',
  `read_time`         DATETIME DEFAULT NULL            COMMENT '阅读时间',
  `deleted`           TINYINT  DEFAULT 0               COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_email_id` (`email_id`),
  KEY `idx_recipient_id` (`recipient_id`),
  KEY `idx_recipient_status` (`recipient_id`, `recipient_status`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='邮件接收者表';

-- ----------------------------
-- 表：group_info  群组表
-- ----------------------------
DROP TABLE IF EXISTS `group_info`;
CREATE TABLE `group_info` (
  `id`             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '群组ID',
  `name`           VARCHAR(100)  NOT NULL              COMMENT '群组名称',
  `description`    VARCHAR(500)  DEFAULT NULL          COMMENT '群组描述',
  `create_user_id` BIGINT        NOT NULL              COMMENT '创建者ID',
  `create_time`    DATETIME      DEFAULT NULL          COMMENT '创建时间',
  `deleted`        TINYINT       DEFAULT 0             COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='群组表';

-- ----------------------------
-- 表：group_member  群组成员表
-- ----------------------------
DROP TABLE IF EXISTS `group_member`;
CREATE TABLE `group_member` (
  `id`       BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `group_id` BIGINT NOT NULL                COMMENT '群组ID',
  `user_id`  BIGINT NOT NULL                COMMENT '用户ID',
  PRIMARY KEY (`id`),
  KEY `idx_group_id` (`group_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='群组成员表';
