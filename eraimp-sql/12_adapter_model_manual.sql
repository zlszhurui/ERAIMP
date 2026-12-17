-- ============================================================================
-- 适配器管理表 · 机型分册字段 — 对齐《机器人接入标准化施工手册》第七章
-- 每个适配器除基础信息外，补充「机型分册」五要素：
--   部署主机 / 网段要求 / 中间件 / SDK 获取入口 / 接口映射说明
-- ============================================================================
USE `eraimp`;

ALTER TABLE `protocol_adapter`
  ADD COLUMN `deploy_host` VARCHAR(512) DEFAULT NULL COMMENT '机型分册:部署主机(机载ORIN/边缘计算设备/内置工控主机)' AFTER `description`,
  ADD COLUMN `deploy_network` VARCHAR(512) DEFAULT NULL COMMENT '机型分册:网段要求(如与机器人同网段192.168.123.x)' AFTER `deploy_host`,
  ADD COLUMN `middleware` VARCHAR(512) DEFAULT NULL COMMENT '机型分册:中间件(ROS2/DDS/MQTT/HTTP及关键环境变量)' AFTER `deploy_network`,
  ADD COLUMN `sdk_entry` VARCHAR(512) DEFAULT NULL COMMENT '机型分册:SDK获取入口(厂商渠道/平台驱动下载)' AFTER `middleware`,
  ADD COLUMN `interface_mapping` TEXT DEFAULT NULL COMMENT '机型分册:接口映射说明(平台能力/命令→厂商接口映射表)' AFTER `sdk_entry`;

-- 为预置适配器回填机型分册示例（参考手册第七章）
UPDATE `protocol_adapter` SET
  `deploy_host` = '机器人本体主机或边缘计算设备（禁止部署到与机器人无关的 X86 服务器）',
  `deploy_network` = '与机器人同网段（ROS2/DDS 发现依赖同网段，有线为主）',
  `middleware` = 'ROS2 + MQTT：确认 ROS_DOMAIN_ID 与 DDS 实现（RMW_IMPLEMENTATION / CYCLONEDDS_URI）',
  `sdk_entry` = '平台「机器人插件接入 → 驱动下载」获取 SDK 模板；机型 SDK 从厂商渠道获取',
  `interface_mapping` = 'get_robot_status←电量/位姿：厂商状态话题\nrobot.control 姿态类（stand/sit_down/lie_down）：厂商运动服务\nmove/joystick 速度控制：厂商速度接口\nrobot.navigation：厂商导航任务接口（task_id 透传，状态轮询映射 move_status）'
WHERE `protocol_type` = 'robdog';

UPDATE `protocol_adapter` SET
  `deploy_host` = '机载二次开发计算单元（如 Jetson Orin NX）或与机器人有线直连的边缘计算设备',
  `deploy_network` = '机器人默认 192.168.123.x 网段，插件主机需同网段（多网卡须绑定正确网卡）',
  `middleware` = 'unitree_sdk2（DDS 直连，CycloneDDS）/ unitree_ros2；G1 另有高层服务接口',
  `sdk_entry` = '宇树官方 GitHub（unitreerobotics）及随机型开发文档',
  `interface_mapping` = '电量：BmsState / 电池状态话题（DDS/ROS2）\n位姿：运动状态 / 里程计话题（LowState / odometry）\n姿态：运动服务姿态接口（SportClient / PoseClient）\n速度：运动服务速度接口\n导航：自研导航栈 / 宇树导航方案（task_id 对齐）\n注意：高频低层接口勿在命令处理线程阻塞轮询；四足趴下需先 stand 才能 move（cannot_move）'
WHERE `manufacturer` = '宇树科技';

UPDATE `protocol_adapter` SET
  `deploy_host` = '机器人内置工控主机（Ubuntu，SSH 管理）或外挂边缘盒子',
  `deploy_network` = '可出网访问厂商云端 API（或局域网直连）',
  `middleware` = '普渡开放平台 HTTP API（RESTful，局域网直连或云端）；部分机型支持 ROS2',
  `sdk_entry` = '普渡开放平台文档与开发者后台（需企业认证申请）',
  `interface_mapping` = '电量：机器人状态查询 API\n位姿/地图：定位 / 当前地图查询 API\n底盘运动：底盘运动控制 API\n点位：厂商点位管理 API（点位 ID 对齐 waypoint_id）\n导航：点对点任务 API（task_id 对齐，任务状态轮询映射 move_status）\n注意：HTTP 适配 handler 内做好超时与异常转错误响应，禁止抛异常断流'
WHERE `manufacturer` = '朗驰';
