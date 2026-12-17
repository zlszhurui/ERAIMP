-- ============================================================================
-- P2 修复: 在 eraimp 库创建 sensor_telemetry 表 (设备服务直连 eraimp 库)
-- 原始脚本将表建在 eraimp_log, 但当前 Java 设备服务只连 eraimp 库
-- ============================================================================

USE `eraimp`;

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

-- 确认 device 表有 is_deleted 列 (逻辑删除)
DROP PROCEDURE IF EXISTS `check_is_deleted`;
DELIMITER //
CREATE PROCEDURE `check_is_deleted`()
BEGIN
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'eraimp' AND TABLE_NAME = 'device' AND COLUMN_NAME = 'is_deleted') THEN
    ALTER TABLE `device` ADD COLUMN `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)';
  END IF;
END //
DELIMITER ;
CALL `check_is_deleted`();
DROP PROCEDURE IF EXISTS `check_is_deleted`;
