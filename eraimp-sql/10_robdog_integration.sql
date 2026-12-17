-- ============================================================================
-- P2: 设备注册与状态展示 — 数据库扩展
-- 执行顺序: 在 09b_fix_remaining.sql 之后
-- ============================================================================

USE `eraimp`;

-- 1. device 表新增机器狗相关字段 (MySQL 5.7 不支持 IF NOT EXISTS)
-- 使用存储过程安全添加列
DROP PROCEDURE IF EXISTS `add_robdog_columns`;
DELIMITER //
CREATE PROCEDURE `add_robdog_columns`()
BEGIN
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'eraimp' AND TABLE_NAME = 'device' AND COLUMN_NAME = 'device_subtype') THEN
    ALTER TABLE `device` ADD COLUMN `device_subtype` VARCHAR(32) DEFAULT NULL COMMENT '设备子型号(CM-M1-A灵动版/CM-M2-S智动版)' AFTER `sub_type`;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'eraimp' AND TABLE_NAME = 'device' AND COLUMN_NAME = 'ros_domain_id') THEN
    ALTER TABLE `device` ADD COLUMN `ros_domain_id` INT DEFAULT 0 COMMENT 'ROS2 Domain ID' AFTER `protocol_type`;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'eraimp' AND TABLE_NAME = 'device' AND COLUMN_NAME = 'ros_node_name') THEN
    ALTER TABLE `device` ADD COLUMN `ros_node_name` VARCHAR(128) DEFAULT NULL COMMENT 'ROS2 节点名称' AFTER `ros_domain_id`;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'eraimp' AND TABLE_NAME = 'device' AND COLUMN_NAME = 'mqtt_client_id') THEN
    ALTER TABLE `device` ADD COLUMN `mqtt_client_id` VARCHAR(128) DEFAULT NULL COMMENT 'MQTT 客户端ID' AFTER `ros_node_name`;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'eraimp' AND TABLE_NAME = 'device' AND COLUMN_NAME = 'firmware_version') THEN
    ALTER TABLE `device` ADD COLUMN `firmware_version` VARCHAR(64) DEFAULT NULL COMMENT '固件版本' AFTER `mqtt_client_id`;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'eraimp' AND TABLE_NAME = 'device' AND COLUMN_NAME = 'last_heartbeat_at') THEN
    ALTER TABLE `device` ADD COLUMN `last_heartbeat_at` DATETIME DEFAULT NULL COMMENT '最后心跳时间' AFTER `firmware_version`;
  END IF;
END //
DELIMITER ;
CALL `add_robdog_columns`();
DROP PROCEDURE IF EXISTS `add_robdog_columns`;

-- 2. 传感器遥测数据表 (高频写入, 使用 eraimp_log 库)
USE `eraimp_log`;

CREATE TABLE IF NOT EXISTS `sensor_telemetry` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `device_id` BIGINT NOT NULL COMMENT '设备ID',
  `device_code` VARCHAR(64) NOT NULL COMMENT '设备编码',
  `sensor_type` VARCHAR(32) NOT NULL COMMENT '传感器类型(device_state/action_state/imu/odom/uwb/rtk/touch/voice_status/task_status/nav_position/pcm)',
  `sensor_data` TEXT NOT NULL COMMENT '传感器数据JSON',
  `quality` VARCHAR(16) DEFAULT 'good' COMMENT '数据质量(good/warn/error)',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`, `created_at`),
  KEY `idx_device_sensor` (`device_id`, `sensor_type`),
  KEY `idx_device_code` (`device_code`),
  KEY `idx_sensor_type` (`sensor_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='传感器遥测数据'
PARTITION BY RANGE (TO_DAYS(created_at)) (
  PARTITION p202609 VALUES LESS THAN (TO_DAYS('2026-10-01')),
  PARTITION p202610 VALUES LESS THAN (TO_DAYS('2026-11-01')),
  PARTITION p202611 VALUES LESS THAN (TO_DAYS('2026-12-01')),
  PARTITION p202612 VALUES LESS THAN (TO_DAYS('2027-01-01')),
  PARTITION p_max VALUES LESS THAN MAXVALUE
);

-- 3. 插入一条机器狗测试设备
USE `eraimp`;
INSERT INTO `device` (`device_code`, `device_name`, `device_type`, `sub_type`, `device_subtype`, `brand`, `model`, `protocol_type`, `ros_domain_id`, `ros_node_name`, `mqtt_client_id`, `status`, `battery_level`, `ip_address`, `port`)
VALUES (
  'ROBDOG-001',
  '四足机器狗-001',
  'robot',
  'quadruped',
  'CM-M2-S',
  '中移科创',
  'CM-M2-S',
  'robdog',
  0,
  'eraimp_bridge',
  'eraimp-bridge-01',
  'online',
  85.00,
  '192.168.123.161',
  1883
) ON DUPLICATE KEY UPDATE `updated_at` = NOW();
