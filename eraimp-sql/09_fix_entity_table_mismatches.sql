-- ============================================================
-- 修复实体类与数据库表的列不匹配问题 (MySQL 5.7 兼容)
-- 数据库: eraimp
-- ============================================================

USE `eraimp`;

-- 使用存储过程安全地添加列（如果不存在才添加）
DELIMITER //
DROP PROCEDURE IF EXISTS add_column_if_not_exists//
CREATE PROCEDURE add_column_if_not_exists(
    IN table_name_param VARCHAR(128),
    IN column_name_param VARCHAR(128),
    IN column_def TEXT
)
BEGIN
    DECLARE col_count INT;
    SELECT COUNT(*) INTO col_count
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = table_name_param
      AND column_name = column_name_param;
    IF col_count = 0 THEN
        SET @sql = CONCAT('ALTER TABLE `', table_name_param, '` ADD COLUMN ', column_def);
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END//

DROP PROCEDURE IF EXISTS rename_column_if_exists//
CREATE PROCEDURE rename_column_if_exists(
    IN table_name_param VARCHAR(128),
    IN old_col VARCHAR(128),
    IN new_col VARCHAR(128),
    IN column_def TEXT
)
BEGIN
    DECLARE old_count INT;
    DECLARE new_count INT;
    SELECT COUNT(*) INTO old_count
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = table_name_param
      AND column_name = old_col;
    SELECT COUNT(*) INTO new_count
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = table_name_param
      AND column_name = new_col;
    IF old_count > 0 AND new_count = 0 THEN
        SET @sql = CONCAT('ALTER TABLE `', table_name_param, '` CHANGE COLUMN `', old_col, '` `', new_col, '` ', column_def);
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END//
DELIMITER ;

-- ============================================================
-- 1. task_definition 表修复
-- ============================================================
CALL rename_column_if_exists('task_definition', 'dag_graph', 'dag_json', "TEXT NOT NULL COMMENT 'DAG图JSON结构'");
CALL add_column_if_not_exists('task_definition', 'skill_id', "`skill_id` BIGINT DEFAULT NULL COMMENT '关联技能ID' AFTER `dag_json`");
CALL add_column_if_not_exists('task_definition', 'priority', "`priority` INT DEFAULT 0 COMMENT '优先级' AFTER `skill_id`");
CALL add_column_if_not_exists('task_definition', 'timeout', "`timeout` INT DEFAULT 3600 COMMENT '超时时间(秒)' AFTER `priority`");
CALL add_column_if_not_exists('task_definition', 'retry_count', "`retry_count` INT DEFAULT 0 COMMENT '重试次数' AFTER `timeout`");

-- ============================================================
-- 2. task_execution 表修复
-- ============================================================
CALL add_column_if_not_exists('task_execution', 'updated_by', "`updated_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人' AFTER `created_by`");

-- ============================================================
-- 3. simulation_record 表修复
-- ============================================================
CALL add_column_if_not_exists('simulation_record', 'start_node_id', "`start_node_id` VARCHAR(64) DEFAULT NULL COMMENT '起始节点ID' AFTER `device_id`");
CALL add_column_if_not_exists('simulation_record', 'end_node_id', "`end_node_id` VARCHAR(64) DEFAULT NULL COMMENT '结束节点ID' AFTER `start_node_id`");
CALL add_column_if_not_exists('simulation_record', 'path_json', "`path_json` TEXT DEFAULT NULL COMMENT '路径JSON' AFTER `end_node_id`");
CALL add_column_if_not_exists('simulation_record', 'result_json', "`result_json` TEXT DEFAULT NULL COMMENT '仿真结果JSON'");
CALL add_column_if_not_exists('simulation_record', 'created_by', "`created_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人'");
CALL add_column_if_not_exists('simulation_record', 'updated_by', "`updated_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人'");
CALL add_column_if_not_exists('simulation_record', 'is_deleted', "`is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除'");

-- ============================================================
-- 4. map_info 表修复
-- ============================================================
CALL rename_column_if_exists('map_info', 'image_url', 'file_path', "VARCHAR(512) DEFAULT NULL COMMENT '地图文件路径'");
CALL add_column_if_not_exists('map_info', 'file_size', "`file_size` BIGINT DEFAULT NULL COMMENT '文件大小(字节)'");
CALL add_column_if_not_exists('map_info', 'origin_x', "`origin_x` DECIMAL(10,2) DEFAULT NULL COMMENT '原点X坐标'");
CALL add_column_if_not_exists('map_info', 'origin_y', "`origin_y` DECIMAL(10,2) DEFAULT NULL COMMENT '原点Y坐标'");
CALL add_column_if_not_exists('map_info', 'device_id', "`device_id` BIGINT DEFAULT NULL COMMENT '关联设备ID'");
CALL add_column_if_not_exists('map_info', 'description', "`description` VARCHAR(512) DEFAULT NULL COMMENT '描述'");
CALL add_column_if_not_exists('map_info', 'updated_by', "`updated_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人'");

-- ============================================================
-- 5. map_point 表修复
-- ============================================================
CALL rename_column_if_exists('map_point', 'pos_x', 'x', "DECIMAL(10,2) NOT NULL COMMENT 'X坐标'");
CALL rename_column_if_exists('map_point', 'pos_y', 'y', "DECIMAL(10,2) NOT NULL COMMENT 'Y坐标'");
CALL rename_column_if_exists('map_point', 'pos_z', 'z', "DECIMAL(10,2) DEFAULT NULL COMMENT 'Z坐标'");
CALL add_column_if_not_exists('map_point', 'created_by', "`created_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人'");
CALL add_column_if_not_exists('map_point', 'updated_by', "`updated_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人'");

-- ============================================================
-- 6. path_resource 表修复
-- ============================================================
CALL rename_column_if_exists('path_resource', 'path_data', 'path_json', "TEXT NOT NULL COMMENT '路径数据JSON'");
CALL add_column_if_not_exists('path_resource', 'description', "`description` VARCHAR(512) DEFAULT NULL COMMENT '描述' AFTER `path_name`");
CALL add_column_if_not_exists('path_resource', 'start_point', "`start_point` VARCHAR(256) DEFAULT NULL COMMENT '起点坐标JSON'");
CALL add_column_if_not_exists('path_resource', 'end_point', "`end_point` VARCHAR(256) DEFAULT NULL COMMENT '终点坐标JSON'");
CALL add_column_if_not_exists('path_resource', 'distance', "`distance` DECIMAL(10,2) DEFAULT NULL COMMENT '路径总距离(米)'");
CALL add_column_if_not_exists('path_resource', 'estimated_time', "`estimated_time` INT DEFAULT NULL COMMENT '预计耗时(秒)'");
CALL add_column_if_not_exists('path_resource', 'created_by', "`created_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人'");
CALL add_column_if_not_exists('path_resource', 'updated_by', "`updated_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人'");

-- ============================================================
-- 7. restricted_zone 表修复
-- ============================================================
CALL rename_column_if_exists('restricted_zone', 'boundary', 'coordinates', "TEXT NOT NULL COMMENT '区域坐标JSON'");
CALL rename_column_if_exists('restricted_zone', 'effective_start', 'start_time', "DATETIME DEFAULT NULL COMMENT '生效开始时间'");
CALL rename_column_if_exists('restricted_zone', 'effective_end', 'end_time', "DATETIME DEFAULT NULL COMMENT '生效结束时间'");
CALL add_column_if_not_exists('restricted_zone', 'description', "`description` VARCHAR(512) DEFAULT NULL COMMENT '描述' AFTER `zone_name`");
CALL add_column_if_not_exists('restricted_zone', 'zone_type', "`zone_type` VARCHAR(32) DEFAULT NULL COMMENT '区域类型'");
CALL add_column_if_not_exists('restricted_zone', 'created_by', "`created_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人'");
CALL add_column_if_not_exists('restricted_zone', 'updated_by', "`updated_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人'");

-- ============================================================
-- 8. scheduling_weight 表修复
-- ============================================================
CALL add_column_if_not_exists('scheduling_weight', 'weight_name', "`weight_name` VARCHAR(128) DEFAULT NULL COMMENT '权重名称'");
CALL add_column_if_not_exists('scheduling_weight', 'weight_type', "`weight_type` VARCHAR(32) DEFAULT NULL COMMENT '权重类型'");
CALL add_column_if_not_exists('scheduling_weight', 'weight_value', "`weight_value` DECIMAL(5,2) DEFAULT NULL COMMENT '权重值'");
CALL add_column_if_not_exists('scheduling_weight', 'description', "`description` VARCHAR(512) DEFAULT NULL COMMENT '描述'");
CALL add_column_if_not_exists('scheduling_weight', 'status', "`status` VARCHAR(16) DEFAULT 'active' COMMENT '状态'");
CALL add_column_if_not_exists('scheduling_weight', 'created_by', "`created_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人'");
CALL add_column_if_not_exists('scheduling_weight', 'updated_by', "`updated_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人'");

-- 同步现有数据
UPDATE `scheduling_weight` SET `weight_name` = `config_name` WHERE `weight_name` IS NULL AND `config_name` IS NOT NULL;

-- ============================================================
-- 9. alarm_record 表修复
-- ============================================================
CALL rename_column_if_exists('alarm_record', 'title', 'alarm_title', "VARCHAR(256) NOT NULL COMMENT '告警标题'");
CALL rename_column_if_exists('alarm_record', 'content', 'alarm_content', "TEXT DEFAULT NULL COMMENT '告警内容'");
CALL rename_column_if_exists('alarm_record', 'level', 'severity', "VARCHAR(16) NOT NULL COMMENT '严重级别'");
CALL add_column_if_not_exists('alarm_record', 'triggered_at', "`triggered_at` DATETIME DEFAULT NULL COMMENT '触发时间'");
CALL add_column_if_not_exists('alarm_record', 'resolved_by', "`resolved_by` VARCHAR(64) DEFAULT NULL COMMENT '解决人'");
CALL add_column_if_not_exists('alarm_record', 'updated_at', "`updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'");
CALL add_column_if_not_exists('alarm_record', 'created_by', "`created_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人'");
CALL add_column_if_not_exists('alarm_record', 'updated_by', "`updated_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人'");
CALL add_column_if_not_exists('alarm_record', 'is_deleted', "`is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除'");

-- 同步现有数据
UPDATE `alarm_record` SET `triggered_at` = `created_at` WHERE `triggered_at` IS NULL;

-- ============================================================
-- 10. alarm_rule 表修复
-- ============================================================
CALL add_column_if_not_exists('alarm_rule', 'rule_code', "`rule_code` VARCHAR(64) DEFAULT NULL COMMENT '规则编码' AFTER `rule_name`");
CALL add_column_if_not_exists('alarm_rule', 'description', "`description` VARCHAR(512) DEFAULT NULL COMMENT '描述' AFTER `rule_code`");
CALL add_column_if_not_exists('alarm_rule', 'alarm_type', "`alarm_type` VARCHAR(32) DEFAULT NULL COMMENT '告警类型'");
CALL add_column_if_not_exists('alarm_rule', 'condition_expression', "`condition_expression` TEXT DEFAULT NULL COMMENT '条件表达式'");
CALL add_column_if_not_exists('alarm_rule', 'threshold', "`threshold` DECIMAL(10,2) DEFAULT NULL COMMENT '阈值'");
CALL add_column_if_not_exists('alarm_rule', 'severity', "`severity` VARCHAR(16) DEFAULT 'warning' COMMENT '严重级别'");
CALL add_column_if_not_exists('alarm_rule', 'notification_enabled', "`notification_enabled` TINYINT DEFAULT 1 COMMENT '是否启用通知'");
CALL add_column_if_not_exists('alarm_rule', 'status', "`status` VARCHAR(16) DEFAULT 'active' COMMENT '状态'");
CALL add_column_if_not_exists('alarm_rule', 'created_by', "`created_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人'");
CALL add_column_if_not_exists('alarm_rule', 'updated_by', "`updated_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人'");

-- 同步旧列数据到新列
UPDATE `alarm_rule` SET `alarm_type` = `rule_type` WHERE `alarm_type` IS NULL AND `rule_type` IS NOT NULL;
UPDATE `alarm_rule` SET `condition_expression` = `condition_json` WHERE `condition_expression` IS NULL AND `condition_json` IS NOT NULL;
UPDATE `alarm_rule` SET `severity` = `level` WHERE `level` IS NOT NULL;
UPDATE `alarm_rule` SET `notification_enabled` = `enabled` WHERE `notification_enabled` IS NULL;

-- ============================================================
-- 11. notification_config 表修复
-- ============================================================
CALL add_column_if_not_exists('notification_config', 'config_name', "`config_name` VARCHAR(128) DEFAULT NULL COMMENT '配置名称' AFTER `channel`");
CALL add_column_if_not_exists('notification_config', 'notification_type', "`notification_type` VARCHAR(32) DEFAULT NULL COMMENT '通知类型' AFTER `config_name`");
CALL add_column_if_not_exists('notification_config', 'recipient', "`recipient` VARCHAR(256) DEFAULT NULL COMMENT '接收者' AFTER `notification_type`");
CALL add_column_if_not_exists('notification_config', 'description', "`description` VARCHAR(512) DEFAULT NULL COMMENT '描述' AFTER `recipient`");
CALL add_column_if_not_exists('notification_config', 'created_by', "`created_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人'");
CALL add_column_if_not_exists('notification_config', 'updated_by', "`updated_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人'");

-- 同步旧列数据到新列
UPDATE `notification_config` SET `config_name` = `channel` WHERE `config_name` IS NULL;
UPDATE `notification_config` SET `notification_type` = `channel` WHERE `notification_type` IS NULL;

-- ============================================================
-- 12. 其他表修复
-- ============================================================
CALL add_column_if_not_exists('task_template', 'updated_by', "`updated_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人' AFTER `created_by`");
CALL add_column_if_not_exists('skill_definition', 'created_by', "`created_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人'");
CALL add_column_if_not_exists('skill_definition', 'updated_by', "`updated_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人'");

-- ============================================================
-- 清理存储过程
-- ============================================================
DROP PROCEDURE IF EXISTS add_column_if_not_exists;
DROP PROCEDURE IF EXISTS rename_column_if_exists;

-- ============================================================
-- 验证脚本执行结果
-- ============================================================
SELECT 'task_definition' AS table_name, COUNT(*) AS column_count FROM information_schema.columns WHERE table_schema = 'eraimp' AND table_name = 'task_definition'
UNION ALL
SELECT 'map_info', COUNT(*) FROM information_schema.columns WHERE table_schema = 'eraimp' AND table_name = 'map_info'
UNION ALL
SELECT 'map_point', COUNT(*) FROM information_schema.columns WHERE table_schema = 'eraimp' AND table_name = 'map_point'
UNION ALL
SELECT 'path_resource', COUNT(*) FROM information_schema.columns WHERE table_schema = 'eraimp' AND table_name = 'path_resource'
UNION ALL
SELECT 'restricted_zone', COUNT(*) FROM information_schema.columns WHERE table_schema = 'eraimp' AND table_name = 'restricted_zone'
UNION ALL
SELECT 'scheduling_weight', COUNT(*) FROM information_schema.columns WHERE table_schema = 'eraimp' AND table_name = 'scheduling_weight'
UNION ALL
SELECT 'alarm_record', COUNT(*) FROM information_schema.columns WHERE table_schema = 'eraimp' AND table_name = 'alarm_record'
UNION ALL
SELECT 'alarm_rule', COUNT(*) FROM information_schema.columns WHERE table_schema = 'eraimp' AND table_name = 'alarm_rule'
UNION ALL
SELECT 'notification_config', COUNT(*) FROM information_schema.columns WHERE table_schema = 'eraimp' AND table_name = 'notification_config'
UNION ALL
SELECT 'simulation_record', COUNT(*) FROM information_schema.columns WHERE table_schema = 'eraimp' AND table_name = 'simulation_record';
