-- ============================================================================
-- 适配器管理表 — 管理不同厂家机器人协议适配器
-- ============================================================================
USE `eraimp`;

CREATE TABLE IF NOT EXISTS `protocol_adapter` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `adapter_code` VARCHAR(64) NOT NULL COMMENT '适配器编码(唯一)',
  `adapter_name` VARCHAR(128) NOT NULL COMMENT '适配器名称',
  `manufacturer` VARCHAR(64) NOT NULL COMMENT '厂家(中移科创/宇树科技/云深处/朗驰/高科)',
  `robot_model` VARCHAR(64) NOT NULL COMMENT '适配机器人型号(CM-M1-A/CM-M2-S/Go2/B1/JM-X)',
  `protocol_type` VARCHAR(32) NOT NULL COMMENT '底层协议类型(robdog/mqtt/ros2/tcp/http)',
  `adapter_type` VARCHAR(32) NOT NULL COMMENT '适配器类型(telemetry/control/status/all)',
  `version` VARCHAR(32) DEFAULT '1.0.0' COMMENT '适配器版本',
  `file_path` VARCHAR(512) DEFAULT NULL COMMENT '适配器文件存储路径',
  `file_name` VARCHAR(255) DEFAULT NULL COMMENT '原始文件名',
  `file_size` BIGINT DEFAULT 0 COMMENT '文件大小(字节)',
  `entry_class` VARCHAR(256) DEFAULT NULL COMMENT '适配器入口类名(Java SPI/Python动态导入)',
  `config_schema` TEXT DEFAULT NULL COMMENT '配置项JSON Schema',
  `status` VARCHAR(16) DEFAULT 'disabled' COMMENT '状态(enabled/disabled/testing)',
  `description` VARCHAR(512) DEFAULT NULL COMMENT '适配器描述',
  `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_adapter_code` (`adapter_code`),
  KEY `idx_manufacturer` (`manufacturer`),
  KEY `idx_robot_model` (`robot_model`),
  KEY `idx_protocol_type` (`protocol_type`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='协议适配器管理';

-- 插入预置适配器数据
INSERT INTO `protocol_adapter` (`adapter_code`, `adapter_name`, `manufacturer`, `robot_model`, `protocol_type`, `adapter_type`, `version`, `entry_class`, `config_schema`, `status`, `description`) VALUES
('robdog-cm-m2s', '中移科创CM-M2-S适配器', '中移科创', 'CM-M2-S', 'robdog', 'all', '1.0.0', 'com.eraimp.adapter.robdog.RobdogAdapter',
 '{"properties":{"mqtt_host":{"type":"string","description":"MQTT服务器地址"},"mqtt_port":{"type":"integer","description":"MQTT端口","default":1883},"ros_domain_id":{"type":"integer","description":"ROS2 Domain ID","default":0}}}',
 'enabled', '中移科创CM-M2-S智动版四足机器人全协议适配，支持遥测采集、动作控制、状态监控'),
('robdog-cm-m1a', '中移科创CM-M1-A适配器', '中移科创', 'CM-M1-A', 'robdog', 'all', '1.0.0', 'com.eraimp.adapter.robdog.RobdogLiteAdapter',
 '{"properties":{"mqtt_host":{"type":"string","description":"MQTT服务器地址"},"mqtt_port":{"type":"integer","description":"MQTT端口","default":1883},"ros_domain_id":{"type":"integer","description":"ROS2 Domain ID","default":0}}}',
 'disabled', '中移科创CM-M1-A灵动版四足机器人适配器，功能子集版本'),
('unitree-go2', '宇树Go2适配器', '宇树科技', 'Go2', 'mqtt', 'telemetry', '1.0.0', 'com.eraimp.adapter.unitree.Go2TelemetryAdapter',
 '{"properties":{"mqtt_host":{"type":"string","description":"MQTT服务器地址"},"mqtt_port":{"type":"integer","description":"MQTT端口","default":1883},"sport_mode":{"type":"string","description":"运动模式","default":"normal"}}',
 'disabled', '宇树Go2机器狗遥测数据采集适配器，支持IMU/里程计/电池状态'),
('langchi-jm-x', '朗驰JM-X巡检机器人适配器', '朗驰', 'JM-X', 'modbus', 'all', '1.0.0', 'com.eraimp.adapter.langchi.JmxAdapter',
 '{"properties":{"tcp_host":{"type":"string","description":"TCP地址"},"tcp_port":{"type":"integer","description":"TCP端口","default":502},"slave_id":{"type":"integer","description":"Modbus从站ID","default":1}}',
 'disabled', '朗驰JM-X巡检机器人Modbus协议适配器');
