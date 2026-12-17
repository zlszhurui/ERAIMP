-- ============================================================
-- ERAIMP 系统管理表 DDL
-- 数据库: eraimp
-- MySQL 5.7.26 兼容
-- 系统用户/角色/权限/字典/区域
-- ============================================================

USE eraimp;

-- ============================================================
-- 1. 系统用户表
-- ============================================================

CREATE TABLE IF NOT EXISTS sys_user (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(64) NOT NULL COMMENT '用户名',
    password        VARCHAR(128) NOT NULL COMMENT '密码(BCrypt加密)',
    nickname        VARCHAR(64) COMMENT '昵称',
    email           VARCHAR(128) COMMENT '邮箱',
    phone           VARCHAR(20) COMMENT '手机号',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '1=正常 0=禁用',
    dept_id         BIGINT COMMENT '部门ID',
    avatar          VARCHAR(256) COMMENT '头像URL',
    remark          VARCHAR(256) COMMENT '备注',
    is_deleted      TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除(0:未删除 1:已删除)',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username),
    INDEX idx_user_status (status),
    INDEX idx_user_dept (dept_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- ============================================================
-- 2. 系统角色表
-- ============================================================

CREATE TABLE IF NOT EXISTS sys_role (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_name       VARCHAR(64) NOT NULL COMMENT '角色名称',
    role_key        VARCHAR(64) NOT NULL COMMENT '角色权限字符串',
    sort            INT NOT NULL DEFAULT 0 COMMENT '排序',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '1=正常 0=禁用',
    is_deleted      TINYINT NOT NULL DEFAULT 0,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_role_key (role_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统角色表';

-- ============================================================
-- 3. 用户角色关联表
-- ============================================================

CREATE TABLE IF NOT EXISTS sys_user_role (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT NOT NULL COMMENT '用户ID',
    role_id         BIGINT NOT NULL COMMENT '角色ID',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_role (user_id, role_id),
    INDEX idx_ur_user (user_id),
    INDEX idx_ur_role (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ============================================================
-- 4. 系统字典表
-- ============================================================

CREATE TABLE IF NOT EXISTS sys_dict (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    dict_name       VARCHAR(64) NOT NULL COMMENT '字典名称',
    dict_type       VARCHAR(64) NOT NULL COMMENT '字典类型',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '1=正常 0=禁用',
    remark          VARCHAR(256) COMMENT '备注',
    is_deleted      TINYINT NOT NULL DEFAULT 0,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_dict_type (dict_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统字典表';

-- ============================================================
-- 5. 系统字典项表
-- ============================================================

CREATE TABLE IF NOT EXISTS sys_dict_item (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    dict_type       VARCHAR(64) NOT NULL COMMENT '字典类型',
    item_label      VARCHAR(128) NOT NULL COMMENT '字典项标签',
    item_value      VARCHAR(64) NOT NULL COMMENT '字典项值',
    sort            INT NOT NULL DEFAULT 0 COMMENT '排序',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '1=正常 0=禁用',
    is_deleted      TINYINT NOT NULL DEFAULT 0,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_dict_item_type (dict_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统字典项表';

-- ============================================================
-- 6. 设备区域表
-- ============================================================

CREATE TABLE IF NOT EXISTS device_area (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    area_code       VARCHAR(64) NOT NULL COMMENT '区域编码',
    area_name       VARCHAR(128) NOT NULL COMMENT '区域名称',
    parent_id       BIGINT NOT NULL DEFAULT 0 COMMENT '父区域ID(0=顶级)',
    sort            INT NOT NULL DEFAULT 0 COMMENT '排序',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '1=正常 0=禁用',
    is_deleted      TINYINT NOT NULL DEFAULT 0,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_area_code (area_code),
    INDEX idx_area_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备区域表';
