-- ============================================================
-- ERAIMP 项目 MySQL 5.7.26 初始化脚本
-- 创建 2 个数据库 + 用户授权
-- 不修改或删除已有实例
-- ============================================================

-- ============================================================
-- 1. 创建数据库
-- ============================================================

-- 业务配置库：设备/地图/任务/技能/调度配置等描述性数据
CREATE DATABASE IF NOT EXISTS eraimp
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

-- 运行历史库：快照/控制记录/任务执行/调度记录/决策溯源/审计日志
CREATE DATABASE IF NOT EXISTS eraimp_log
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

-- ============================================================
-- 2. 创建项目专用用户
-- 密码: Eraimp@2026 (可修改)
-- ============================================================
CREATE USER IF NOT EXISTS 'eraimp'@'localhost' IDENTIFIED BY 'Eraimp@2026';
CREATE USER IF NOT EXISTS 'eraimp'@'127.0.0.1' IDENTIFIED BY 'Eraimp@2026';
CREATE USER IF NOT EXISTS 'eraimp'@'%' IDENTIFIED BY 'Eraimp@2026';

-- ============================================================
-- 3. 授权
-- eraimp 用户仅能访问 eraimp 和 eraimp_log 两个库
-- 无法看到或操作其他已有数据库
-- ============================================================
GRANT ALL PRIVILEGES ON eraimp.* TO 'eraimp'@'localhost';
GRANT ALL PRIVILEGES ON eraimp.* TO 'eraimp'@'127.0.0.1';
GRANT ALL PRIVILEGES ON eraimp.* TO 'eraimp'@'%';

GRANT ALL PRIVILEGES ON eraimp_log.* TO 'eraimp'@'localhost';
GRANT ALL PRIVILEGES ON eraimp_log.* TO 'eraimp'@'127.0.0.1';
GRANT ALL PRIVILEGES ON eraimp_log.* TO 'eraimp'@'%';

FLUSH PRIVILEGES;

-- ============================================================
-- 4. 验证
-- ============================================================
SELECT user, host FROM mysql.user WHERE user = 'eraimp';
SHOW DATABASES LIKE 'eraimp%';
