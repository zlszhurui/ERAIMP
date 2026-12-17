-- ============================================================
-- 设备表结构修正脚本
-- 1. 添加缺失的列: is_deleted, created_by, updated_by
-- 2. 修改 auth_config 从 JSON 改为 TEXT（MySQL 5.7 兼容）
-- 说明: status 保持 varchar 类型（online/offline/fault）
-- ============================================================

USE `eraimp`;

-- 1. 添加逻辑删除列
ALTER TABLE `device` ADD COLUMN IF NOT EXISTS `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记（0=未删除，1=已删除）';

-- 2. 添加创建人/更新人列
ALTER TABLE `device` ADD COLUMN IF NOT EXISTS `created_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人';
ALTER TABLE `device` ADD COLUMN IF NOT EXISTS `updated_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人';

-- 3. 修改 auth_config 从 JSON 改为 TEXT
ALTER TABLE `device` MODIFY COLUMN `auth_config` TEXT COMMENT '认证配置（JSON字符串）';

-- 4. 验证修改结果
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_DEFAULT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'eraimp' AND TABLE_NAME = 'device'
ORDER BY ORDINAL_POSITION;
