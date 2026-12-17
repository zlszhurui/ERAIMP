-- ============================================================================
-- ERAIMP 14_asset_ledger_table.sql
-- 设备台账（biz_asset）建表与种子数据（MySQL 5.7，eraimp 库）
-- 设备新增唯一入口：台账登记 → 接入流程 → device 表 → 设备管理页展示
-- 种子与 device 表（7 台在册设备）及前端 accessMock 严格同源
-- ============================================================================

CREATE TABLE IF NOT EXISTS `biz_asset` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `asset_no` VARCHAR(64) NOT NULL COMMENT '资产编号（与设备编码同源）',
  `device_name` VARCHAR(128) NOT NULL,
  `device_type` VARCHAR(32) DEFAULT NULL COMMENT 'robot-dog/robot-wheel/camera/ai-glasses/drone',
  `brand_model` VARCHAR(128) DEFAULT NULL,
  `sn` VARCHAR(128) DEFAULT NULL,
  `firmware_version` VARCHAR(32) DEFAULT NULL,
  `arrival_date` DATE DEFAULT NULL,
  `scene` VARCHAR(64) DEFAULT NULL,
  `status` VARCHAR(16) DEFAULT 'inventory' COMMENT 'inventory/enrolling/verifying/trial/active/retired',
  `remark` VARCHAR(255) DEFAULT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_asset_no` (`asset_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备台账-资产表';

-- ---- 种子数据 ----
INSERT INTO `biz_asset` (`asset_no`, `device_name`, `device_type`, `brand_model`, `sn`, `firmware_version`, `arrival_date`, `scene`, `status`, `remark`) VALUES
-- 与 device 表在册设备一一对应（正向闭环：设备管理页每台设备台账可查）
('DEV_ROBOT_001', '巡检机器人A', 'robot-wheel', '国自 GR-200', 'GR20020260001', 'v2.3.1', '2025-11-20', '数据中心', 'active', '平台首批接入，日常机房巡检'),
('DEV_ROBOT_002', '巡检机器人B', 'robot-wheel', '国自 GR-200', 'GR20020260002', 'v2.3.1', '2025-11-20', '营业厅', 'active', '营业厅引导巡检'),
('DEV_DRONE_001', '巡检无人机01', 'drone', '大疆 M30', 'DJI2026M30001', 'v1.0.8', '2026-01-15', '数据中心', 'active', '机房顶部巡航'),
('DEV_CAMERA_001', '机房监控摄像头01', 'camera', '海康 DS-2DF8', 'HKV2026CAM001', 'v5.7.2', '2025-09-10', '数据中心', 'active', '机房球机，接入视频监控'),
('DEV_CAMERA_002', '大厅监控摄像头02', 'camera', '海康 DS-2DF8', 'HKV2026CAM002', 'v5.7.2', '2025-09-10', '营业厅', 'active', '大厅球机，当前故障维修中'),
('ROBDOG-001', '四足机器狗-001', 'robot-dog', '中移科创 CM-M2-S', 'UD-GO2-2026-00001', 'v1.8.4', '2026-09-15', '数据中心', 'trial', '试运行第4天，掉线率0.3%达标'),
('1222004229866666660002099', 'GO2-002', 'robot-dog', '杭研 GO2', '1222004229866666660002099', 'v1.1.4', '2026-10-08', '数据中心', 'active', '真机在线，遥测正常上报'),
-- 台账流程设备（未接入/接入中/待验证/退役，不进入设备管理页）
('ROBDOG-002', '宇树 Go2（在用·数据中心巡检）', 'robot-dog', 'Unitree Go2 Edu', 'UD-GO2-2026-00002', 'v1.8.3', '2026-08-20', '数据中心', 'active', '已纳入调度池，绑定告警规则'),
('ROBDOG-003', '宇树 Go2（新到仓库）', 'robot-dog', 'Unitree Go2 Edu', 'UD-GO2-2026-00003', 'v1.8.4', '2026-10-18', '数据中心', 'inventory', '待拆箱验收'),
('ROBDOG-004', '绝影 X30（适配器部署中）', 'robot-dog', '绝影 Inspire X30', 'JY-X30-2026-00004', 'v2.1.0', '2026-10-10', '营业厅', 'enrolling', '感知主机部署 robotserver_sdk 中'),
('ROBDOG-005', '宇树 Go2（退役·故障下架）', 'robot-dog', 'Unitree Go2 Edu', 'UD-GO2-2026-00005', 'v1.7.2', '2025-11-03', '数据中心', 'retired', '电机故障无法修复，2026-09 退役'),
('PUDU-BELLA-01', '普渡 Bellabot（待验证）', 'robot-wheel', '普渡 Bellabot Pro', 'PD-BLBT-2026-00001', 'v3.3.1', '2026-09-28', '工业厂区', 'verifying', '平台注册完成，等联调验收');
