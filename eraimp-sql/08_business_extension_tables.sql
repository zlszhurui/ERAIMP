-- ============================================================
-- 业务扩展表：任务编排、地图、资源库、调度、告警、算法管理
-- 数据库: eraimp
-- ============================================================

USE `eraimp`;

-- ============================================================
-- 1. 任务编排相关表
-- ============================================================

-- 任务定义表（DAG 图结构）
CREATE TABLE IF NOT EXISTS `task_definition` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `task_code` VARCHAR(64) NOT NULL COMMENT '任务编码',
  `task_name` VARCHAR(128) NOT NULL COMMENT '任务名称',
  `task_type` VARCHAR(32) NOT NULL COMMENT '任务类型: inspection/patrol/delivery/emergency',
  `scene_type` VARCHAR(32) DEFAULT NULL COMMENT '场景类型',
  `dag_graph` TEXT NOT NULL COMMENT 'DAG图JSON结构',
  `description` VARCHAR(512) DEFAULT NULL COMMENT '任务描述',
  `status` VARCHAR(16) NOT NULL DEFAULT 'draft' COMMENT '状态: draft/published/archived',
  `department_id` BIGINT DEFAULT NULL COMMENT '部门ID',
  `created_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
  `updated_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_code` (`task_code`),
  KEY `idx_task_type` (`task_type`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务定义表';

-- 任务执行实例表
CREATE TABLE IF NOT EXISTS `task_execution` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `task_definition_id` BIGINT NOT NULL COMMENT '任务定义ID',
  `task_code` VARCHAR(64) NOT NULL COMMENT '任务编码',
  `device_id` BIGINT DEFAULT NULL COMMENT '执行设备ID',
  `status` VARCHAR(16) NOT NULL DEFAULT 'pending' COMMENT '状态: pending/running/paused/completed/failed',
  `priority` VARCHAR(16) NOT NULL DEFAULT 'normal' COMMENT '优先级: normal/urgent/emergency',
  `progress` INT NOT NULL DEFAULT 0 COMMENT '执行进度(0-100)',
  `current_stage` VARCHAR(64) DEFAULT NULL COMMENT '当前阶段',
  `started_at` DATETIME DEFAULT NULL COMMENT '开始时间',
  `completed_at` DATETIME DEFAULT NULL COMMENT '完成时间',
  `error_message` TEXT DEFAULT NULL COMMENT '错误信息',
  `result_data` TEXT DEFAULT NULL COMMENT '执行结果JSON',
  `created_by` VARCHAR(64) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_task_def_id` (`task_definition_id`),
  KEY `idx_device_id` (`device_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务执行实例表';

-- 任务模板表
CREATE TABLE IF NOT EXISTS `task_template` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `template_name` VARCHAR(128) NOT NULL COMMENT '模板名称',
  `template_type` VARCHAR(32) NOT NULL COMMENT '模板类型',
  `scene_type` VARCHAR(32) DEFAULT NULL,
  `dag_template` TEXT NOT NULL COMMENT 'DAG模板JSON',
  `param_schema` TEXT DEFAULT NULL COMMENT '参数JSON Schema',
  `description` VARCHAR(512) DEFAULT NULL,
  `department_id` BIGINT DEFAULT NULL,
  `created_by` VARCHAR(64) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_template_type` (`template_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务模板表';

-- 技能定义表
CREATE TABLE IF NOT EXISTS `skill_definition` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `skill_code` VARCHAR(64) NOT NULL COMMENT '技能编码',
  `skill_name` VARCHAR(128) NOT NULL COMMENT '技能名称',
  `skill_type` VARCHAR(32) NOT NULL COMMENT '类型: movement/detection/control/interaction',
  `param_schema` TEXT DEFAULT NULL COMMENT '参数JSON Schema',
  `description` VARCHAR(512) DEFAULT NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'active',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_skill_code` (`skill_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='技能定义表';

-- 仿真记录表
CREATE TABLE IF NOT EXISTS `simulation_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `task_definition_id` BIGINT NOT NULL,
  `device_id` BIGINT NOT NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'pending' COMMENT 'pending/running/completed/failed',
  `speed` INT NOT NULL DEFAULT 1 COMMENT '仿真倍速1-10',
  `total_distance` DECIMAL(10,2) DEFAULT NULL COMMENT '总距离(m)',
  `total_time` DECIMAL(10,2) DEFAULT NULL COMMENT '总时间(s)',
  `total_power` DECIMAL(10,2) DEFAULT NULL COMMENT '总功耗(Wh)',
  `remaining_battery` DECIMAL(5,2) DEFAULT NULL COMMENT '剩余电量(%)',
  `return_power_needed` DECIMAL(10,2) DEFAULT NULL COMMENT '返程所需电量',
  `feasibility` VARCHAR(20) DEFAULT NULL COMMENT '可行: feasible/needs_optimization/infeasible',
  `risks_json` TEXT DEFAULT NULL COMMENT '风险列表JSON',
  `report_json` TEXT DEFAULT NULL COMMENT '仿真报告JSON',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_task_def_id` (`task_definition_id`),
  KEY `idx_device_id` (`device_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仿真记录表';

-- ============================================================
-- 2. 地图相关表
-- ============================================================

-- 地图表
CREATE TABLE IF NOT EXISTS `map_info` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `map_code` VARCHAR(64) NOT NULL COMMENT '地图编码',
  `map_name` VARCHAR(128) NOT NULL COMMENT '地图名称',
  `map_type` VARCHAR(32) NOT NULL DEFAULT 'indoor' COMMENT '类型: indoor/outdoor',
  `width` DECIMAL(10,2) DEFAULT NULL COMMENT '宽度(m)',
  `height` DECIMAL(10,2) DEFAULT NULL COMMENT '高度(m)',
  `resolution` DECIMAL(10,4) DEFAULT NULL COMMENT '分辨率(m/pixel)',
  `image_url` VARCHAR(512) DEFAULT NULL COMMENT '地图图片URL',
  `status` VARCHAR(16) NOT NULL DEFAULT 'active',
  `version` INT NOT NULL DEFAULT 1 COMMENT '版本号',
  `created_by` VARCHAR(64) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_map_code` (`map_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地图信息表';

-- 地图版本历史表
CREATE TABLE IF NOT EXISTS `map_version_history` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `map_id` BIGINT NOT NULL,
  `version` INT NOT NULL,
  `snapshot` TEXT NOT NULL COMMENT '地图快照JSON',
  `change_type` VARCHAR(32) DEFAULT NULL COMMENT '变更类型: add_point/add_area/edit/delete',
  `change_desc` VARCHAR(256) DEFAULT NULL,
  `created_by` VARCHAR(64) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_map_id` (`map_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地图版本历史表';

-- 地图点位表
CREATE TABLE IF NOT EXISTS `map_point` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `map_id` BIGINT NOT NULL,
  `point_code` VARCHAR(64) NOT NULL,
  `point_name` VARCHAR(128) NOT NULL,
  `point_type` VARCHAR(32) DEFAULT NULL COMMENT '类型: inspection/charging/parking/landmark',
  `pos_x` DECIMAL(10,2) NOT NULL COMMENT 'X坐标',
  `pos_y` DECIMAL(10,2) NOT NULL COMMENT 'Y坐标',
  `pos_z` DECIMAL(10,2) DEFAULT NULL COMMENT 'Z坐标',
  `description` VARCHAR(256) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_map_id` (`map_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地图点位表';

-- ============================================================
-- 3. 资源库相关表
-- ============================================================

-- 路径资源表
CREATE TABLE IF NOT EXISTS `path_resource` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `map_id` BIGINT NOT NULL,
  `path_code` VARCHAR(64) NOT NULL,
  `path_name` VARCHAR(128) NOT NULL,
  `path_data` TEXT NOT NULL COMMENT '路径数据JSON（坐标点序列）',
  `path_type` VARCHAR(32) DEFAULT NULL COMMENT '类型: patrol/transport/emergency',
  `status` VARCHAR(16) NOT NULL DEFAULT 'active',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_map_id` (`map_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='路径资源表';

-- 禁行区域表
CREATE TABLE IF NOT EXISTS `restricted_zone` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `map_id` BIGINT DEFAULT NULL,
  `zone_code` VARCHAR(64) NOT NULL,
  `zone_name` VARCHAR(128) NOT NULL,
  `boundary` TEXT NOT NULL COMMENT '边界坐标JSON（多边形顶点序列）',
  `is_universal` TINYINT NOT NULL DEFAULT 1 COMMENT '是否全局禁行',
  `effective_start` DATETIME DEFAULT NULL COMMENT '生效开始时间',
  `effective_end` DATETIME DEFAULT NULL COMMENT '生效结束时间',
  `is_recurring` TINYINT NOT NULL DEFAULT 0 COMMENT '是否周期性',
  `recurring_rule` VARCHAR(512) DEFAULT NULL COMMENT '周期规则JSON',
  `reason` VARCHAR(256) DEFAULT NULL COMMENT '禁行原因',
  `status` VARCHAR(16) NOT NULL DEFAULT 'active',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_zone_code` (`zone_code`),
  KEY `idx_map_id` (`map_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='禁行区域表';

-- 设备-禁行区域关联表
CREATE TABLE IF NOT EXISTS `device_zone_relation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `zone_id` BIGINT NOT NULL,
  `device_id` BIGINT NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_zone_id` (`zone_id`),
  KEY `idx_device_id` (`device_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备-禁行区域关联表';

-- ============================================================
-- 4. 调度相关表
-- ============================================================

-- 调度权重配置表
CREATE TABLE IF NOT EXISTS `scheduling_weight` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `config_name` VARCHAR(64) NOT NULL,
  `weight_distance` DECIMAL(5,2) NOT NULL DEFAULT 30.00 COMMENT '距离权重(%)',
  `weight_battery` DECIMAL(5,2) NOT NULL DEFAULT 20.00 COMMENT '电量权重(%)',
  `weight_proficiency` DECIMAL(5,2) NOT NULL DEFAULT 20.00 COMMENT '熟练度权重(%)',
  `weight_load` DECIMAL(5,2) NOT NULL DEFAULT 15.00 COMMENT '负载权重(%)',
  `weight_response` DECIMAL(5,2) NOT NULL DEFAULT 15.00 COMMENT '响应速度权重(%)',
  `is_default` TINYINT NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调度权重配置表';

-- 调度记录表
CREATE TABLE IF NOT EXISTS `scheduling_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `task_id` BIGINT NOT NULL,
  `device_id` BIGINT NOT NULL,
  `total_score` DECIMAL(5,2) NOT NULL COMMENT '总分',
  `score_distance` DECIMAL(5,2) DEFAULT NULL,
  `score_battery` DECIMAL(5,2) DEFAULT NULL,
  `score_proficiency` DECIMAL(5,2) DEFAULT NULL,
  `score_load` DECIMAL(5,2) DEFAULT NULL,
  `score_response` DECIMAL(5,2) DEFAULT NULL,
  `selected` TINYINT NOT NULL DEFAULT 0 COMMENT '是否入选',
  `reason` VARCHAR(512) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调度记录表';

-- 任务抢占记录表
CREATE TABLE IF NOT EXISTS `task_preemption_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `high_task_id` BIGINT NOT NULL COMMENT '高优先级任务ID',
  `low_task_id` BIGINT NOT NULL COMMENT '低优先级任务ID',
  `device_id` BIGINT NOT NULL,
  `progress_snapshot` TEXT DEFAULT NULL COMMENT '进度快照JSON',
  `status` VARCHAR(16) NOT NULL DEFAULT 'preempted' COMMENT 'preempted/resumed/completed',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `resolved_at` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_device_id` (`device_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务抢占记录表';

-- ============================================================
-- 5. 告警相关表
-- ============================================================

-- 告警规则表
CREATE TABLE IF NOT EXISTS `alarm_rule` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `rule_name` VARCHAR(128) NOT NULL,
  `rule_type` VARCHAR(32) NOT NULL COMMENT '类型: temperature/gas/power/fire/intrusion',
  `device_id` BIGINT DEFAULT NULL COMMENT '设备ID（空=全局）',
  `condition_json` TEXT NOT NULL COMMENT '条件JSON',
  `level` VARCHAR(16) NOT NULL DEFAULT 'warning' COMMENT '级别: info/warning/serious/error',
  `enabled` TINYINT NOT NULL DEFAULT 1,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_rule_type` (`rule_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='告警规则表';

-- 告警记录表
CREATE TABLE IF NOT EXISTS `alarm_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `rule_id` BIGINT DEFAULT NULL,
  `device_id` BIGINT DEFAULT NULL,
  `alarm_type` VARCHAR(32) NOT NULL COMMENT '告警类型',
  `level` VARCHAR(16) NOT NULL COMMENT '级别: info/warning/serious/error',
  `title` VARCHAR(256) NOT NULL,
  `content` TEXT DEFAULT NULL,
  `location` VARCHAR(128) DEFAULT NULL,
  `value` DECIMAL(10,2) DEFAULT NULL COMMENT '触发值',
  `threshold` DECIMAL(10,2) DEFAULT NULL COMMENT '阈值',
  `image_url` VARCHAR(512) DEFAULT NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'active' COMMENT 'active/acknowledged/resolved',
  `acknowledged_by` VARCHAR(64) DEFAULT NULL,
  `acknowledged_at` DATETIME DEFAULT NULL,
  `resolved_at` DATETIME DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_device_id` (`device_id`),
  KEY `idx_level` (`level`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='告警记录表';

-- ============================================================
-- 6. 算法管理相关表
-- ============================================================

-- 算法模型表
CREATE TABLE IF NOT EXISTS `algorithm_model` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `algo_name` VARCHAR(128) NOT NULL,
  `algo_type` VARCHAR(32) NOT NULL COMMENT '类型: detection/classification/segmentation/anomaly',
  `version` VARCHAR(32) NOT NULL DEFAULT '1.0.0',
  `model_path` VARCHAR(512) NOT NULL COMMENT '模型文件路径(MinIO)',
  `model_size` BIGINT DEFAULT NULL COMMENT '模型大小(bytes)',
  `description` VARCHAR(512) DEFAULT NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'uploaded' COMMENT 'uploaded/testing/deployed/undeployed',
  `deploy_target` VARCHAR(128) DEFAULT NULL COMMENT '部署目标GPU节点',
  `gpu_usage` VARCHAR(128) DEFAULT NULL COMMENT 'GPU使用量',
  `accuracy` DECIMAL(5,2) DEFAULT NULL COMMENT '精度(%)',
  `latency_ms` INT DEFAULT NULL COMMENT '推理延迟(ms)',
  `created_by` VARCHAR(64) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_algo_type` (`algo_type`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='算法模型表';

-- 算法版本表
CREATE TABLE IF NOT EXISTS `algorithm_version` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `algo_id` BIGINT NOT NULL,
  `version` VARCHAR(32) NOT NULL,
  `model_path` VARCHAR(512) NOT NULL,
  `changelog` TEXT DEFAULT NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'active',
  `created_by` VARCHAR(64) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_algo_id` (`algo_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='算法版本表';

-- ============================================================
-- 7. 规则引擎相关表
-- ============================================================

-- 规则管线表
CREATE TABLE IF NOT EXISTS `rule_pipeline` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `pipeline_name` VARCHAR(128) NOT NULL,
  `pipeline_data` TEXT NOT NULL COMMENT '管线结构JSON（节点+边）',
  `description` VARCHAR(512) DEFAULT NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'active',
  `created_by` VARCHAR(64) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='规则管线表';

-- 决策溯源表
CREATE TABLE IF NOT EXISTS `decision_trace` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `trace_code` VARCHAR(64) NOT NULL,
  `pipeline_id` BIGINT NOT NULL,
  `trace_data` TEXT NOT NULL COMMENT '溯源数据JSON',
  `status` VARCHAR(16) NOT NULL DEFAULT 'success',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_trace_code` (`trace_code`),
  KEY `idx_pipeline_id` (`pipeline_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='决策溯源表';

-- ============================================================
-- 8. 通知配置表
-- ============================================================

CREATE TABLE IF NOT EXISTS `notification_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `channel` VARCHAR(32) NOT NULL COMMENT '渠道: popup/sms/email/app/webhook',
  `enabled` TINYINT NOT NULL DEFAULT 1,
  `config_json` TEXT DEFAULT NULL COMMENT '渠道配置JSON',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_channel` (`channel`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知配置表';

-- ============================================================
-- 9. 初始化数据
-- ============================================================

-- 技能定义
INSERT INTO `skill_definition` (`skill_code`, `skill_name`, `skill_type`, `param_schema`, `description`) VALUES
('move_to', '移动到目标点', 'movement', '{"type":"object","properties":{"target":{"type":"object"},"speed":{"type":"number","default":1.0}},"required":["target"]}', '移动设备到指定坐标'),
('capture_photo', '拍照采集', 'detection', '{"type":"object","properties":{"camera_id":{"type":"string"}}}', '使用摄像头拍照'),
('collect_temperature', '温度采集', 'detection', '{"type":"object","properties":{"sensor_id":{"type":"string"}}}', '采集温度传感器数据'),
('speak', '语音播报', 'interaction', '{"type":"object","properties":{"text":{"type":"string"},"lang":{"type":"string","default":"zh-CN"},"speed":{"type":"integer","default":100},"volume":{"type":"integer","default":80}},"required":["text"]}', '语音合成播报'),
('stop_movement', '停止移动', 'control', '{}', '停止设备移动'),
('charge', '返回充电', 'movement', '{"type":"object","properties":{"dock_id":{"type":"string"}}}', '返回充电桩充电'),
('detect_anomaly', '异常检测', 'detection', '{"type":"object","properties":{"model_id":{"type":"integer"}}}', 'AI异常检测'),
('upload_data', '数据上传', 'interaction', '{"type":"object","properties":{"data_type":{"type":"string"}}}', '上传采集数据');

-- 调度默认权重
INSERT INTO `scheduling_weight` (`config_name`, `weight_distance`, `weight_battery`, `weight_proficiency`, `weight_load`, `weight_response`, `is_default`) VALUES
('默认权重配置', 30.00, 20.00, 20.00, 15.00, 15.00, 1);

-- 通知渠道默认配置
INSERT INTO `notification_config` (`channel`, `enabled`, `config_json`) VALUES
('popup', 1, '{"position":"top-right","duration":5000}'),
('sms', 0, '{"api_url":"","template_code":""}'),
('email', 0, '{"smtp_host":"","smtp_port":25}'),
('app', 0, '{"api_url":""}'),
('webhook', 0, '{"url":"","secret":""}');

-- 示例地图
INSERT INTO `map_info` (`map_code`, `map_name`, `map_type`, `width`, `height`, `resolution`, `status`) VALUES
('MAP_001', '1号机房平面图', 'indoor', 50.00, 30.00, 0.0500, 'active'),
('MAP_002', '厂区室外地图', 'outdoor', 500.00, 300.00, 0.1000, 'active');

-- 示例告警规则
INSERT INTO `alarm_rule` (`rule_name`, `rule_type`, `condition_json`, `level`, `enabled`) VALUES
('温度超限告警', 'temperature', '{"field":"temperature","operator":">","threshold":60.0}', 'serious', 1),
('电量低告警', 'power', '{"field":"battery","operator":"<","threshold":20.0}', 'warning', 1),
('火灾检测告警', 'fire', '{"field":"fire_detected","operator":"==","threshold":true}', 'error', 1);
