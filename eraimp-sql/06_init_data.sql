-- ============================================================
-- ERAIMP 初始化数据
-- 数据库: eraimp / eraimp_log
-- MySQL 5.7.26 兼容
-- ============================================================

USE eraimp;

-- ============================================================
-- 1. 系统用户初始数据
-- ============================================================

-- admin 用户，密码: admin123 (开发阶段明文存储，生产环境应使用 BCrypt)
INSERT INTO sys_user (username, password, nickname, email, phone, status, remark) VALUES
('admin', 'admin123', '系统管理员', 'admin@eraimp.com', '13800000000', 1, '超级管理员'),
('operator', 'admin123', '操作员', 'operator@eraimp.com', '13800000001', 1, '日常操作人员');

-- ============================================================
-- 2. 系统角色初始数据
-- ============================================================

INSERT INTO sys_role (role_name, role_key, sort, status) VALUES
('超级管理员', 'admin', 1, 1),
('操作员', 'operator', 2, 1),
('访客', 'guest', 3, 1);

-- ============================================================
-- 3. 用户角色关联
-- ============================================================

INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),  -- admin -> 超级管理员
(2, 2);  -- operator -> 操作员

-- ============================================================
-- 4. 系统字典初始数据
-- ============================================================

INSERT INTO sys_dict (dict_name, dict_type, remark) VALUES
('设备状态', 'device_status', '设备在线状态'),
('设备类型', 'device_type', '设备类型分类'),
('协议类型', 'protocol_type', '设备通信协议'),
('任务状态', 'task_status', '任务执行状态'),
('系统状态', 'sys_normal_disable', '系统通用正常/禁用');

-- ============================================================
-- 5. 系统字典项初始数据
-- ============================================================

INSERT INTO sys_dict_item (dict_type, item_label, item_value, sort) VALUES
('device_status', '在线', 'online', 1),
('device_status', '离线', 'offline', 2),
('device_status', '故障', 'fault', 3),
('device_status', '维护中', 'maintenance', 4),

('device_type', '巡检机器人', 'robot', 1),
('device_type', '无人机', 'drone', 2),
('device_type', '摄像头', 'camera', 3),
('device_type', '传感器', 'sensor', 4),
('device_type', '充电桩', 'charger', 5),

('protocol_type', 'MQTT', 'mqtt', 1),
('protocol_type', 'Modbus TCP', 'modbus', 2),
('protocol_type', 'OPC UA', 'opcua', 3),
('protocol_type', 'HTTP', 'http', 4),
('protocol_type', 'TCP', 'tcp', 5),
('protocol_type', 'UDP', 'udp', 6),

('task_status', '待执行', 'pending', 1),
('task_status', '执行中', 'running', 2),
('task_status', '已完成', 'completed', 3),
('task_status', '已取消', 'cancelled', 4),
('task_status', '执行失败', 'failed', 5),

('sys_normal_disable', '正常', '1', 1),
('sys_normal_disable', '禁用', '0', 2);

-- ============================================================
-- 6. 设备区域初始数据
-- ============================================================

INSERT INTO device_area (area_code, area_name, parent_id, sort) VALUES
('AREA_001', 'A栋数据中心', 0, 1),
('AREA_002', 'B栋营业厅', 0, 2),
('AREA_003', '室外区域', 0, 3);

INSERT INTO device_area (area_code, area_name, parent_id, sort) VALUES
('AREA_001_01', 'A栋1层机房', 1, 1),
('AREA_001_02', 'A栋2层机房', 1, 2),
('AREA_002_01', 'B栋1层大厅', 2, 1);

-- ============================================================
-- 7. 产品初始数据
-- ============================================================

INSERT INTO product (product_code, product_name, brand, model, device_type, default_config) VALUES
('PROD_ROBOT_001', '巡检机器人V2', '国自', 'GR-200', 'robot', '{"max_speed": 1.5, "battery_capacity": 4800}'),
('PROD_DRONE_001', '巡检无人机M30', '大疆', 'M30', 'drone', '{"max_flight_time": 31, "max_speed": 23}'),
('PROD_CAMERA_001', '球型摄像机', '海康', 'DS-2DF8', 'camera', '{"resolution": "4K", "zoom": "30x"}');

-- ============================================================
-- 8. 设备初始数据
-- ============================================================

INSERT INTO device (device_code, device_name, device_type, sub_type, brand, model, serial_number, area_id, ip_address, port, protocol_type, status, battery_level, product_id, install_time, responsible_person) VALUES
('DEV_ROBOT_001', '巡检机器人A', 'robot', 'inspection', '国自', 'GR-200', 'GR20020260001', 4, '192.168.1.101', 502, 'modbus', 'online', 85.50, 1, '2026-08-15 10:00:00', '张三'),
('DEV_ROBOT_002', '巡检机器人B', 'robot', 'inspection', '国自', 'GR-200', 'GR20020260002', 5, '192.168.1.102', 502, 'modbus', 'online', 72.30, 1, '2026-08-15 10:30:00', '李四'),
('DEV_DRONE_001', '巡检无人机01', 'drone', 'inspection', '大疆', 'M30', 'DJI2026M30001', 6, '192.168.1.201', 1883, 'mqtt', 'offline', 0.00, 2, '2026-09-01 09:00:00', '张三'),
('DEV_CAMERA_001', '机房监控摄像头01', 'camera', NULL, '海康', 'DS-2DF8', 'HKV2026CAM001', 4, '192.168.1.301', 80, 'http', 'online', NULL, 3, '2026-07-20 14:00:00', '王五'),
('DEV_CAMERA_002', '大厅监控摄像头02', 'camera', NULL, '海康', 'DS-2DF8', 'HKV2026CAM002', 6, '192.168.1.302', 80, 'http', 'fault', NULL, 3, '2026-07-20 14:30:00', '王五');

-- ============================================================
-- 9. 协议插件初始数据
-- ============================================================

INSERT INTO protocol_plugin (protocol_type, plugin_name, plugin_version, plugin_class, status) VALUES
('mqtt', 'MQTT协议适配器', '1.0.0', 'com.eraimp.edge.adapter.MqttAdapter', 'active'),
('modbus', 'Modbus TCP适配器', '1.0.0', 'com.eraimp.edge.adapter.ModbusAdapter', 'active'),
('opcua', 'OPC UA适配器', '1.0.0', 'com.eraimp.edge.adapter.OpcUaAdapter', 'active'),
('http', 'HTTP轮询适配器', '1.0.0', 'com.eraimp.edge.adapter.HttpAdapter', 'active');

-- ============================================================
-- 10. 物理模型参数初始数据
-- ============================================================

INSERT INTO physics_model_config (device_type, max_speed, power_consumption_move, power_consumption_idle, power_consumption_action, detection_duration, battery_capacity) VALUES
('robot', 1.50, 12.5000, 5.0000, 8.0000, 3.00, 4800.00),
('drone', 23.00, 0.0000, 0.0000, 0.0000, 2.00, 350.00);

-- ============================================================
-- 11. 调度权重配置初始数据
-- ============================================================

INSERT INTO scheduling_weight_config (config_name, weight_distance, weight_battery, weight_proficiency, weight_load, weight_response, is_template, scene_type) VALUES
('默认调度配置', 20.00, 20.00, 20.00, 20.00, 20.00, 1, 'data_center');

-- ============================================================
-- 12. 技能初始数据
-- ============================================================

INSERT INTO skill (skill_code, skill_name, skill_type, device_type, param_schema, execution_handler) VALUES
('SKL_MOVE_TO', '移动到点位', 'movement', 'robot', '{"target_point": {"type": "string", "required": true}}', 'MoveToSkillHandler'),
('SKL_INSPECT', '设备巡检', 'detection', 'robot', '{"inspection_points": {"type": "array", "required": true}}', 'InspectSkillHandler'),
('SKL_CHARGE', '自动充电', 'control', 'robot', '{"charging_station": {"type": "string", "required": true}}', 'ChargeSkillHandler'),
('SKL_TAKE_PHOTO', '拍照', 'interaction', 'camera', '{"resolution": {"type": "string", "default": "4K"}}', 'TakePhotoSkillHandler');
