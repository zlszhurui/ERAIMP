-- ============================================================
-- 13：任务编排旧表补列（对齐 entity 字段）+ 17 域种子数据重放
-- 背景：biz_map/biz_zone/biz_navpoint/biz_bizobj/biz_skill/biz_route
--       已由早期 SQL 建立（若依风格 create_time/del_flag，zone 用 polygon），
--       而 entity 按 12 号 DDL 字段书写（createdAt/isDeleted/xCoord...），
--       本脚本补齐缺失列，使 MyBatis-Plus 生成的 SQL 可直接执行。
-- ============================================================
USE eraimp;

-- ---- biz_map：补 robot_map_id / created_at / is_deleted ----
ALTER TABLE `biz_map` ADD COLUMN `robot_map_id` VARCHAR(64) DEFAULT NULL COMMENT '机器人侧地图ID（同步来源）';
ALTER TABLE `biz_map` ADD COLUMN `created_at` DATETIME DEFAULT NULL COMMENT '创建时间';
ALTER TABLE `biz_map` ADD COLUMN `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除';
UPDATE `biz_map` SET `created_at` = `create_time`, `is_deleted` = IF(`del_flag`='2',1,0);

-- ---- biz_zone：补矩形坐标 + created_at / is_deleted ----
ALTER TABLE `biz_zone` ADD COLUMN `x_coord` DECIMAL(10,2) DEFAULT NULL COMMENT '区域左下角 X（米）';
ALTER TABLE `biz_zone` ADD COLUMN `y_coord` DECIMAL(10,2) DEFAULT NULL COMMENT '区域左下角 Y（米）';
ALTER TABLE `biz_zone` ADD COLUMN `width` DECIMAL(10,2) DEFAULT NULL COMMENT '区域宽（米）';
ALTER TABLE `biz_zone` ADD COLUMN `height` DECIMAL(10,2) DEFAULT NULL COMMENT '区域高（米）';
ALTER TABLE `biz_zone` ADD COLUMN `created_at` DATETIME DEFAULT NULL COMMENT '创建时间';
ALTER TABLE `biz_zone` ADD COLUMN `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除';
UPDATE `biz_zone` SET `created_at` = `create_time`, `is_deleted` = IF(`del_flag`='2',1,0);
UPDATE `biz_zone` SET `x_coord`=0.30,`y_coord`=0.50,`width`=4.90,`height`=1.80 WHERE `zone_id`=10;
UPDATE `biz_zone` SET `x_coord`=0.30,`y_coord`=5.20,`width`=4.40,`height`=2.00 WHERE `zone_id`=11;
UPDATE `biz_zone` SET `x_coord`=6.20,`y_coord`=0.40,`width`=2.20,`height`=1.50 WHERE `zone_id`=12;
UPDATE `biz_zone` SET `x_coord`=0.30,`y_coord`=1.90,`width`=6.20,`height`=1.90 WHERE `zone_id`=13;
UPDATE `biz_zone` SET `x_coord`=7.40,`y_coord`=0.40,`width`=1.90,`height`=1.50 WHERE `zone_id`=14;
UPDATE `biz_zone` SET `x_coord`=-0.20,`y_coord`=4.20,`width`=19.40,`height`=12.00 WHERE `zone_id`=15;

-- ---- biz_navpoint：补 created_at / is_deleted ----
ALTER TABLE `biz_navpoint` ADD COLUMN `created_at` DATETIME DEFAULT NULL COMMENT '创建时间';
ALTER TABLE `biz_navpoint` ADD COLUMN `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除';
UPDATE `biz_navpoint` SET `created_at` = `create_time`, `is_deleted` = IF(`del_flag`='2',1,0);

-- ---- biz_bizobj：补 created_at / is_deleted ----
ALTER TABLE `biz_bizobj` ADD COLUMN `created_at` DATETIME DEFAULT NULL COMMENT '创建时间';
ALTER TABLE `biz_bizobj` ADD COLUMN `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除';
UPDATE `biz_bizobj` SET `created_at` = `create_time`, `is_deleted` = IF(`del_flag`='2',1,0);

-- ---- biz_skill：补 created_at / is_deleted ----
ALTER TABLE `biz_skill` ADD COLUMN `created_at` DATETIME DEFAULT NULL COMMENT '创建时间';
ALTER TABLE `biz_skill` ADD COLUMN `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除';
UPDATE `biz_skill` SET `created_at` = `create_time`, `is_deleted` = IF(`del_flag`='2',1,0);

-- ---- biz_route：补 created_at / is_deleted ----
ALTER TABLE `biz_route` ADD COLUMN `created_at` DATETIME DEFAULT NULL COMMENT '创建时间';
ALTER TABLE `biz_route` ADD COLUMN `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除';
UPDATE `biz_route` SET `created_at` = `create_time`, `is_deleted` = IF(`del_flag`='2',1,0);

-- ---- 机器人侧地图（同步地图数据源）----
INSERT INTO `biz_robot_map` (`device_id`,`robot_map_id`,`map_name`,`scene`,`resolution`,`grid_width`,`grid_height`,`version_no`,`version_note`,`navpoints`) VALUES
('A002','RMAP-001','DC-01 B2 机房','数据中心',0.0500,1800,1100,'v2.1','机器人端 SLAM 最新建图','[{"navCode":"N-B2-01","navName":"B2 西排 03 号柜前","xCoord":1.20,"yCoord":2.50,"theta":1.5708,"poiType":"goal"},{"navCode":"N-B2-02","navName":"B2 西排 07 号柜前","xCoord":2.80,"yCoord":2.50,"theta":1.5708,"poiType":"goal"},{"navCode":"N-B2-03","navName":"B2 西排 12 号柜前","xCoord":4.20,"yCoord":2.50,"theta":1.5708,"poiType":"goal"},{"navCode":"DOCK-B2","navName":"B2 充电座","xCoord":9.00,"yCoord":1.00,"theta":3.1415,"poiType":"dock"}]'),
('A002','RMAP-002','仓库主通道','仓储物流',0.0800,1200,900,'v1.0','入库口至出库口通道建图','[{"navCode":"N-W-01","navName":"入库口","xCoord":0.50,"yCoord":0.50,"theta":0.0,"poiType":"waypoint"},{"navCode":"N-W-02","navName":"货架 A 区","xCoord":3.00,"yCoord":4.00,"theta":1.5708,"poiType":"goal"},{"navCode":"N-W-03","navName":"出库口","xCoord":8.00,"yCoord":7.50,"theta":3.1415,"poiType":"waypoint"}]'),
('A004','RMAP-301','测试场地','测试验证',0.0500,900,700,'v0.9','建图验证阶段产物','[{"navCode":"N-T-01","navName":"起点","xCoord":0.50,"yCoord":0.50,"theta":0.0,"poiType":"waypoint"},{"navCode":"N-T-02","navName":"5 号导航点","xCoord":4.00,"yCoord":3.00,"theta":1.5708,"poiType":"goal"},{"navCode":"DOCK-T","navName":"测试场充电座","xCoord":7.50,"yCoord":1.00,"theta":3.1415,"poiType":"dock"}]'),
('A006','RMAP-601','大厅二层','办公大厅',0.0300,1400,900,'v1.4','二层送餐路线建图','[{"navCode":"N-F2-01","navName":"电梯口","xCoord":1.00,"yCoord":1.00,"theta":0.0,"poiType":"waypoint"},{"navCode":"N-F2-02","navName":"茶水间","xCoord":5.00,"yCoord":3.50,"theta":1.5708,"poiType":"goal"},{"navCode":"N-F2-03","navName":"会议区","xCoord":8.00,"yCoord":3.50,"theta":1.5708,"poiType":"goal"}]');

-- ---- OTA 资源包 10 ----
INSERT INTO `biz_ota_package` (`pkg_id`,`pkg_name`,`pkg_type`,`device_model`,`version`,`size_mb`,`status`,`release_note`,`release_time`) VALUES
(1,'Go2 固件 v1.8.5','firmware','Unitree Go2','v1.8.5',86,'released','优化电机温控策略，修复 WiFi 断连','2026-10-20 10:00:00'),
(2,'Go2 固件 v1.8.4','firmware','Unitree Go2','v1.8.4',85,'deprecated','基线版本','2026-09-02 09:00:00'),
(3,'适配器 eraimp-adapter v2.3.0','adapter','Unitree Go2','v2.3.0',32,'released','新增视频推流参数、重连退避优化','2026-10-18 16:30:00'),
(4,'普渡 PuduOS SDK 适配 v1.0.3','apk','普渡 D5W','v1.0.3',24,'released','修复点位监听丢事件','2026-10-15 11:20:00'),
(5,'绝影 X30 robotserver v1.2.1','adapter','绝影 X30','v1.2.1',41,'testing','导航 SDK 升级，灰度验证中','2026-10-22 14:00:00'),
(6,'绝影 X30 robotserver v1.2.0','adapter','绝影 X30','v1.2.0',40,'released','首版稳定版，双厂区已部署','2026-09-25 09:30:00'),
(7,'Bellabot 适配 APK v1.0.2','apk','普渡 Bellabot','v1.0.2',22,'released','PuduOS 自拉起稳定性修复','2026-09-14 15:00:00'),
(8,'CAM 摄像头固件 v2.4.0','firmware','IPC 通用','v2.4.0',18,'released','夜间降噪优化，ONVIF 兼容修复','2026-10-11 10:10:00'),
(9,'Go2 固件 v1.9.0-beta','firmware','Unitree Go2','v1.9.0-beta',91,'testing','新运动控制算法，测试环境验证中，勿用于生产','2026-10-23 08:30:00'),
(10,'语音播报资源包 2026.10','resource','通用','v2026.10',12,'released','新增营业厅话术 3 条、巡检播报 2 条','2026-10-08 14:20:00');

-- ---- OTA 升级任务 14 ----
INSERT INTO `biz_ota_task` (`task_id`,`pkg_id`,`pkg_name`,`device_code`,`device_name`,`strategy`,`progress`,`status`,`start_time`,`end_time`) VALUES
(901,1,'Go2 固件 v1.8.5','ROBDOG-002','宇树 Go2（在用·数据中心巡检）','gray',100,'success','2026-10-21 02:00:00','2026-10-21 02:18:42'),
(902,3,'适配器 eraimp-adapter v2.3.0','ROBDOG-001','宇树 Go2（试运行第 4 天）','gray',100,'success','2026-10-21 02:20:00','2026-10-21 02:24:10'),
(903,3,'适配器 eraimp-adapter v2.3.0','ROBDOG-002','宇树 Go2（在用·数据中心巡检）','gray',100,'success','2026-10-21 02:26:00','2026-10-21 02:30:55'),
(904,4,'普渡 PuduOS SDK 适配 v1.0.3','PUDU-D5W-001','普渡 D5W（一号营业厅）','all',100,'success','2026-10-20 03:00:00','2026-10-20 03:06:30'),
(905,5,'绝影 X30 robotserver v1.2.1','JUEYING-X30-001','绝影 X30（一号厂区）','gray',62,'running','2026-10-23 09:40:00',NULL),
(906,1,'Go2 固件 v1.8.5','ROBDOG-003','宇树 Go2（新到仓库）','gray',34,'paused','2026-10-23 01:00:00',NULL),
(907,1,'Go2 固件 v1.8.5','JUEYING-X30-002','绝影 X30（二号厂区）','gray',88,'failed','2026-10-22 23:10:00','2026-10-22 23:25:41'),
(908,8,'CAM 摄像头固件 v2.4.0','CAM-001','CAM-001（数据中心 B1 东走廊）','all',100,'success','2026-10-19 01:30:00','2026-10-19 01:31:52'),
(909,8,'CAM 摄像头固件 v2.4.0','CAM-003','CAM-003（园区 A 区西侧）','all',100,'success','2026-10-19 01:33:00','2026-10-19 01:34:40'),
(910,8,'CAM 摄像头固件 v2.4.0','CAM-002','CAM-002（营业厅入口）','all',12,'failed','2026-10-19 01:36:00','2026-10-19 01:38:03'),
(911,7,'Bellabot 适配 APK v1.0.2','PUDU-BELLA-01','普渡 Bellabot（待验证）','gray',100,'success','2026-10-16 04:00:00','2026-10-16 04:05:12'),
(912,6,'绝影 X30 robotserver v1.2.0','JUEYING-X30-002','绝影 X30（二号厂区）','gray',100,'success','2026-10-12 02:00:00','2026-10-12 02:09:35'),
(913,10,'语音播报资源包 2026.10','ROBDOG-002','宇树 Go2（在用·数据中心巡检）','gray',100,'success','2026-10-17 22:00:00','2026-10-17 22:01:08'),
(914,4,'普渡 PuduOS SDK 适配 v1.0.3','PUDU-D5W-002','普渡 D5W（二号营业厅）','gray',100,'success','2026-10-15 03:10:00','2026-10-15 03:15:44');

-- ---- 设备影子 9 ----
INSERT INTO `biz_device_shadow` (`device_id`,`device_code`,`device_name`,`online`,`sync_state`,`reported`,`desired`,`last_sync_time`) VALUES
('A002','ROBDOG-002','宇树 Go2（在用·数据中心巡检）',1,'synced','{"speedLimit":1.2,"volume":70,"lightMode":"auto","lowBatteryThreshold":20}','{"speedLimit":1.2,"volume":70,"lightMode":"auto","lowBatteryThreshold":20}','2026-10-23 09:50:12'),
('A001','ROBDOG-001','宇树 Go2（试运行第 4 天）',1,'pending','{"speedLimit":1.0,"volume":60,"lightMode":"off","lowBatteryThreshold":15}','{"speedLimit":0.8,"volume":80,"lightMode":"breath","lowBatteryThreshold":25}','2026-10-23 09:30:44'),
('A004','ROBDOG-004','绝影 X30（适配器部署中）',0,'pending','{"speedLimit":1.5,"volume":50,"lightMode":"off","lowBatteryThreshold":15}','{"speedLimit":1.2,"volume":65,"lightMode":"auto","lowBatteryThreshold":20}','2026-10-22 18:02:10'),
('A006','PUDU-BELLA-01','普渡 Bellabot（待验证）',1,'synced','{"speedLimit":0.9,"volume":75,"lightMode":"auto","lowBatteryThreshold":20}','{"speedLimit":0.9,"volume":75,"lightMode":"auto","lowBatteryThreshold":20}','2026-10-23 09:48:03'),
('A003','ROBDOG-003','宇树 Go2（新到仓库）',0,'none',NULL,'{"speedLimit":1.0,"volume":60,"lightMode":"off","lowBatteryThreshold":15}',NULL),
('A007','PUDU-D5W-001','普渡 D5W（一号营业厅）',1,'synced','{"speedLimit":0.8,"volume":80,"lightMode":"on","lowBatteryThreshold":18}','{"speedLimit":0.8,"volume":80,"lightMode":"on","lowBatteryThreshold":18}','2026-10-23 09:52:31'),
('A008','JUEYING-X30-001','绝影 X30（一号厂区）',1,'pending','{"speedLimit":1.4,"volume":55,"lightMode":"auto","lowBatteryThreshold":22}','{"speedLimit":1.2,"volume":55,"lightMode":"auto","lowBatteryThreshold":22}','2026-10-23 09:41:20'),
('A011','JUEYING-X30-002','绝影 X30（二号厂区）',1,'synced','{"speedLimit":1.2,"volume":50,"lightMode":"off","lowBatteryThreshold":20}','{"speedLimit":1.2,"volume":50,"lightMode":"off","lowBatteryThreshold":20}','2026-10-23 09:53:16'),
('A010','PUDU-D5W-002','普渡 D5W（二号营业厅）',0,'pending','{"speedLimit":0.8,"volume":70,"lightMode":"on","lowBatteryThreshold":18}','{"speedLimit":0.7,"volume":85,"lightMode":"breath","lowBatteryThreshold":20}','2026-10-22 21:15:37');

-- ---- 维保工单 11 ----
INSERT INTO `biz_maint_order` (`order_id`,`order_no`,`device_code`,`device_name`,`fault_type`,`priority`,`source`,`status`,`reporter`,`handler`,`description`,`create_time`,`finish_time`) VALUES
(501,'WO-20261018-01','ROBDOG-005','宇树 Go2（退役·故障下架）','motor','high','alarm','closed','系统告警','王工','右后腿驱动电机故障 E-003，无法修复','2026-09-12 08:30:00','2026-09-30 17:20:00'),
(502,'WO-20261020-01','ROBDOG-001','宇树 Go2（试运行第 4 天）','battery','medium','inspection','processing','李运维','赵工','电池循环 486 次、健康度 82%，申请更换电池组','2026-10-20 10:15:00',NULL),
(503,'WO-20261021-01','CAM-002','CAM-002（营业厅入口）','camera','medium','alarm','processing','系统告警','钱工','RTSP 拉流成功但画面黑屏，疑似镜头模组故障','2026-10-21 08:35:00',NULL),
(504,'WO-20261022-01','JUEYING-X30-002','绝影 X30（二号厂区）','sensor','low','inspection','pending','周巡检','','激光雷达镜面轻微积灰，例行清洁校准','2026-10-22 15:40:00',NULL),
(505,'WO-20261022-02','PUDU-D5W-002','普渡 D5W（二号营业厅）','motor','high','alarm','pending','系统告警','','左前轮驱动异响，待现场确认','2026-10-22 19:05:00',NULL),
(506,'WO-20261023-01','ROBDOG-003','宇树 Go2（新到仓库）','structure','low','inspection','pending','仓储-孙敏','','到货开箱检查发现左前腿外壳轻微划痕，不影响功能，待评估','2026-10-23 08:50:00',NULL),
(507,'WO-20261016-01','CAM-003','CAM-003（园区 A 区西侧）','camera','medium','inspection','closed','周巡检','钱工','镜片进灰导致夜间画质下降，清洁后恢复','2026-10-16 11:00:00','2026-10-16 14:30:00'),
(508,'WO-20261010-01','PUDU-BELLA-01','普渡 Bellabot（待验证）','sensor','medium','inspection','closed','李运维','赵工','托盘到位传感器漂移，偶发误报，更换传感器','2026-10-10 09:20:00','2026-10-11 16:45:00'),
(509,'WO-20261006-01','JUEYING-X30-001','绝影 X30（一号厂区）','structure','low','inspection','closed','周巡检','王工','履带张紧度偏低，调整至标准值并路试确认','2026-10-06 14:10:00','2026-10-06 17:55:00'),
(510,'WO-20261023-02','ROBDOG-004','绝影 X30（适配器部署中）','communication','medium','inspection','processing','admin','李工','适配器连接 ws://36.140.161.235:8091 间歇性断开，排查 WiFi 信号','2026-10-23 09:05:00',NULL),
(511,'WO-20261019-01','PUDU-D5W-002','普渡 D5W（二号营业厅）','other','low','inspection','processing','运营-王芳','钱工','语音播报偶发杂音，疑似扬声器进尘，待清洁更换','2026-10-19 16:25:00',NULL);

-- ---- 维保备件 10 ----
INSERT INTO `biz_maint_part` (`part_id`,`part_code`,`part_name`,`spec`,`stock`,`safety_stock`,`unit`,`supplier`,`last_in_time`) VALUES
(1,'BAT-GO2-01','Go2 电池组','8000mAh 22.2V',3,2,'块','宇树官方','2026-09-28'),
(2,'MOT-GO2-R','Go2 关节电机（右后）','GO-M8010-6',1,2,'个','宇树官方','2026-08-15'),
(3,'CAM-LENS-2M','200 万像素镜头模组','M12 2.8mm',5,3,'个','海康供应','2026-10-10'),
(4,'LIDAR-CLEAN','激光雷达清洁套装','无尘布+清洁液',12,5,'套','京东工业','2026-10-05'),
(5,'WHL-PD-D5W','D5W 驱动轮总成','左/右通用',0,1,'套','普渡官方','2026-07-20'),
(6,'BAT-JY-X30','绝影 X30 电池组','12000mAh 44.4V',2,2,'块','深铃官方','2026-09-18'),
(7,'ANT-GO2-WIFI','Go2 WiFi 天线模块','2.4G/5G 双频',4,2,'个','宇树官方','2026-10-01'),
(8,'SEN-BELLA-TRAY','Bellabot 托盘传感器','红外对射式',1,1,'个','普渡官方','2026-08-22'),
(9,'CAM-SEAL-IP66','摄像头防水胶圈','Φ60 通用',8,4,'个','本地采购','2026-10-12'),
(10,'PAD-GO2-FOOT','Go2 足端橡胶垫（四只装）','耐磨 TPE',6,3,'套','宇树官方','2026-09-05');

-- ---- 电子围栏 8 ----
INSERT INTO `biz_fence` (`fence_id`,`fence_name`,`map_name`,`shape`,`x`,`y`,`width`,`height`,`time_policy`,`action`,`devices`,`enabled`,`today_events`,`fence_desc`) VALUES
(1,'B2 机房核心区','DC-01 B1 机房','rect',5.8,3.0,2.6,2.4,'00:00-24:00 全天生效','estop','全部机器狗',1,0,'核心机柜区，任何时刻禁止进入，越界即远程急停'),
(2,'营业厅客流高峰限制区','接待大厅','rect',0.2,0.2,3.0,1.4,'工作日 11:30-13:30、17:00-19:00','reroute','PUDU-D5W-001/002',1,2,'高峰期前台排队区，机器人绕行避让'),
(3,'厂区施工区（临时）','园区 A 区','rect',8.0,6.0,5.0,4.0,'2026-10-20 ~ 2026-11-05','estop','JUEYING-X30-001/002',1,1,'施工队作业区，临时围栏，工期结束自动失效'),
(4,'数据中心装卸区','DC-01 B1 机房','rect',-0.5,-0.5,1.2,1.2,'仅夜间 22:00-06:00 放行，白天禁行','reroute','全部设备',0,0,'白天货运装卸，夜间才允许机器人通行'),
(5,'充电桩安全缓冲区','DC-01 B1 机房','rect',7.0,0.2,1.8,1.6,'00:00-24:00 全天生效','alarm','除充电中设备外',1,1,'充电桩周边 1.6m 缓冲区，非充电任务进入仅告警提醒'),
(6,'消防通道禁停区','接待大厅','rect',3.2,3.2,4.6,0.9,'00:00-24:00 全天生效','estop','全部轮式机器人',1,0,'大厅消防通道，禁止滞留，途经需 30s 内通过'),
(7,'危险品仓库（西侧）','园区 A 区','rect',1.0,12.0,6.0,5.0,'00:00-24:00 全天生效','estop','全部设备',1,0,'危化品存储区，绝对禁区，围栏事件同步安保平台'),
(8,'厂区东门限速提醒区','园区 A 区','rect',17.0,2.0,4.0,3.0,'工作日 07:30-09:00、17:30-19:00','alarm','JUEYING-X30-001/002',1,3,'人流高峰出入时段，进入自动降速至 0.8m/s 并告警记录');

-- ---- IoT 设备 8 ----
INSERT INTO `biz_iot_device` (`iot_id`,`iot_code`,`iot_name`,`iot_type`,`location`,`protocol`,`online`,`extra`,`create_time`) VALUES
(1,'ELEV-L1','1 号客梯','elevator','办公大厅','TCP 自定义',1,'当前楼层 1F · 梯门关闭','2026-09-05'),
(2,'ELEV-F2','货梯（机器人专用）','elevator','办公大厅北侧','TCP 自定义',1,'当前楼层 2F · 机器人模式','2026-09-05'),
(3,'GATE-E01','东门闸机','gate','园区 A 区东门','HTTP',1,'常开模式（联动时自动放行）','2026-09-12'),
(4,'DOOR-DC01','数据中心 B1 门禁','door','DC-01 B1 入口','WebSocket',1,'刷卡+平台双重校验','2026-08-30'),
(5,'DOOR-HALL','营业厅玻璃门','door','接待大厅','HTTP',0,'离线（电源故障，已建维保工单）','2026-09-18'),
(6,'SHUTTER-W1','西侧卷帘门','door','园区 A 区西侧仓库','Modbus TCP',1,'关闭状态 · 支持远程开启','2026-10-08'),
(7,'FIRE-DC01','消防联动模块','fire','DC-01 B1','HTTP',1,'待命 · 与告警中心联动','2026-08-30'),
(8,'LIGHT-HALL','大厅照明控制','light','接待大厅','HTTP',1,'当前亮度 60% · 节能模式','2026-09-25');

-- ---- IoT 联动策略 7 ----
INSERT INTO `biz_iot_policy` (`policy_id`,`policy_name`,`trigger_expr`,`actions`,`devices`,`iot_codes`,`timeout_sec`,`enabled`,`today_triggers`) VALUES
(1,'跨楼层配送乘梯','任务类型=运输 且 跨楼层（1F→2F）','呼叫货梯至出发层 → 机器人进梯 → 到达层开门放行','PUDU-BELLA-01','ELEV-F2',120,1,6),
(2,'机房巡检门禁联动','任务进入 DC-01 B1 半径 5m','门禁校验任务签名 → 远程开门 → 通行后关门','ROBDOG-001/002/003','DOOR-DC01',60,1,4),
(3,'园区巡逻过闸','巡逻路线经过东门','闸机临时放行 30s','JUEYING-X30-001/002','GATE-E01',30,1,2),
(4,'营业厅玻璃门联动（维修中）','引导任务经过大厅门口','开门 → 通行 → 关门','PUDU-D5W-001/002','DOOR-HALL',45,0,0),
(5,'周末仓库取送联动','周六/周日 任务目的地=西侧仓库','远程开启卷帘门 → 机器人入内 → 15 分钟无任务自动关门','JUEYING-X30-002','SHUTTER-W1',180,1,1),
(6,'消防告警疏散联动','消防模块触发火警信号','全部设备急停 → 引导设备切换疏散话术 → 大厅照明全开','全部设备','FIRE-DC01, LIGHT-HALL',10,0,0),
(7,'闭店照明节能联动','每日 21:00 闭店巡检开始','大厅照明降至 30% → 巡检完成后仅保留安全照明','PUDU-D5W-001','LIGHT-HALL',30,1,1);

-- ---- 定时计划 8 ----
INSERT INTO `biz_sched_plan` (`plan_id`,`plan_name`,`task_template`,`cron`,`cron_label`,`device_scope`,`route_name`,`conflict_check`,`holiday_skip`,`enabled`,`last_run_time`,`last_run_result`,`next_run_time`) VALUES
(1,'数据中心夜巡','A 区机柜巡检','0 0 2 * * ?','每日 02:00','按调度引擎分配','东排+南排巡检路线',1,1,1,'2026-10-23 02:00:03','success','2026-10-24 02:00:00'),
(2,'营业厅早迎宾','大厅引导','0 30 8 * * MON-FRI ?','工作日 08:30','指定 PUDU-D5W-001','大厅引导路线',1,1,1,'2026-10-23 08:30:01','success','2026-10-24 08:30:00'),
(3,'厂区午后巡逻','园区巡逻','0 0 14 * * ?','每日 14:00','按调度引擎分配','园区巡逻路线',1,0,1,'2026-10-23 14:00:02','timeout','2026-10-24 14:00:00'),
(4,'机房周度红外测温','机柜红外测温','0 0 9 ? * MON','每周一 09:00','指定 JUEYING-X30-001','东排巡检路线',1,1,0,'2026-10-21 09:00:00','success','2026-10-28 09:00:00'),
(5,'数据中心午间复查','B 区机柜巡检','0 30 12 * * ?','每日 12:30','指定 ROBDOG-002','南排巡检路线',1,1,1,'2026-10-23 12:30:01','success','2026-10-24 12:30:00'),
(6,'营业厅闭店安全巡检','闭店巡更','0 0 21 * * ?','每日 21:00','指定 PUDU-D5W-001','大厅引导路线',0,0,1,'2026-10-22 21:00:02','success','2026-10-23 21:00:00'),
(7,'周末厂区深度巡检','园区巡逻（深度）','0 0 10 ? * SAT','每周六 10:00','指定 JUEYING-X30-002','园区巡逻路线',1,0,1,'2026-10-18 10:00:03','timeout','2026-10-25 10:00:00'),
(8,'摄像头镜头月度清洁','镜头清洁检查','0 0 9 1 * ?','每月 1 日 09:00','人工工单（CAM-001/002/003）','—',0,1,1,'2026-10-01 09:00:00','success','2026-11-01 09:00:00');

-- ---- 任务审批 10 ----
INSERT INTO `biz_approval` (`approval_id`,`task_name`,`task_type`,`risk_level`,`applicant`,`apply_time`,`reason`,`status`,`approver`,`decide_time`,`opinion`) VALUES
(701,'B2 机房应急巡检（进入禁区外围）','inspection','high','值班员-刘明','2026-10-23 09:15:22','客户报障，需进入 B2 禁区外围核查 12 号柜供电','pending',NULL,NULL,NULL),
(702,'跨区域配送（数据中心→办公大厅）','transport','medium','运营-张倩','2026-10-23 08:40:10','设备配件紧急转运，跨 2 个导航分区','pending',NULL,NULL,NULL),
(703,'夜间厂区无人巡逻（延长至 23:00）','patrol','medium','安保-陈刚','2026-10-22 20:05:44','近期厂区周边有施工队夜间出入','approved','主管-李强','2026-10-22 20:22:31','同意，注意避让施工区'),
(704,'营业厅高峰期增加导览频次','escort','low','运营-王芳','2026-10-22 11:30:00','周五客流高峰，引导路线加密一倍','approved','主管-李强','2026-10-22 11:45:12','同意'),
(705,'机房消防演练联动测试','other','high','安全-周涛','2026-10-21 15:20:30','演练需触发设备急停与疏散引导','rejected','主管-李强','2026-10-21 16:02:15','时间与客户业务冲突，改期至 10-28'),
(706,'节假日加班巡检排程（10-26 重跑）','inspection','low','值班员-刘明','2026-10-23 10:02:15','节假日甲方要求增加一次午间巡检','pending',NULL,NULL,NULL),
(707,'ROBDOG-001 电池更换作业（停机 2h）','maintenance','medium','维保-赵工','2026-10-23 08:10:40','电池健康度 82%，申请工单更换并临时退出调度池','pending',NULL,NULL,NULL),
(708,'新路线「西走廊巡检」启用前试运行','inspection','low','运营-张倩','2026-10-20 09:35:18','新建成路线需空载试运行 3 天','approved','主管-李强','2026-10-20 10:01:02','同意，试运行期间限速 0.8m/s'),
(709,'维保人员禁区临时通行（DOCK-02 侧）','maintenance','high','维保-钱工','2026-10-19 14:20:33','更换 CAM-002 镜头需进入营业厅限行区','approved','主管-李强','2026-10-19 14:45:50','同意，需现场安保陪同'),
(710,'外场演示设备外出（会展中心）','other','high','市场-孙悦','2026-10-17 13:55:07','行业展会演示，需调拨 2 台设备出园区','rejected','主管-李强','2026-10-17 15:30:44','当前在用设备不足，建议改用演示租户数据远程讲解');

-- ---- 回充策略 7 ----
INSERT INTO `biz_charge_policy` (`policy_id`,`device_code`,`device_name`,`low_soc`,`resume_soc`,`dock_code`,`queue_mode`,`reject_below`,`enabled`) VALUES
(1,'ROBDOG-002','宇树 Go2（在用·数据中心巡检）',20,85,'DOCK-01','nearest',15,1),
(2,'ROBDOG-001','宇树 Go2（试运行第 4 天）',25,80,'DOCK-02','nearest',15,1),
(3,'PUDU-BELLA-01','普渡 Bellabot（待验证）',18,90,'DOCK-LOBBY-01','queue',10,1),
(4,'JUEYING-X30-001','绝影 X30（一号厂区）',22,85,'DOCK-T','queue',12,0),
(5,'ROBDOG-003','宇树 Go2（新到仓库）',20,85,'DOCK-01','nearest',15,0),
(6,'PUDU-D5W-001','普渡 D5W（一号营业厅）',18,95,'DOCK-LOBBY-01','queue',10,1),
(7,'JUEYING-X30-002','绝影 X30（二号厂区）',20,85,'DOCK-T2','nearest',12,1);

-- ---- 通知渠道 6 ----
INSERT INTO `biz_notify_channel` (`channel_id`,`channel_name`,`channel_type`,`receivers`,`enabled`,`today_sent`,`last_send_time`) VALUES
(1,'短信通道（移动）','sms','值班手机组 137****2211 等 5 人',1,3,'2026-10-23 09:21:50'),
(2,'邮件通道','email','ops@example.com; leader@example.com',1,6,'2026-10-23 09:21:51'),
(3,'企业微信机器人','wecom','「ERAIMP 告警群」webhook',1,11,'2026-10-23 09:42:20'),
(4,'钉钉机器人','dingtalk','未配置',0,0,NULL),
(5,'电话语音外呼（紧急）','phone','值班主管 139****0033；备份 138****6677',1,1,'2026-10-23 02:07:55'),
(6,'飞书机器人','feishu','「运维值班室」群 webhook',0,0,NULL);

-- ---- 通知升级规则 6 ----
INSERT INTO `biz_notify_escalation` (`esc_id`,`name`,`match_level`,`first_notify`,`timeout_min`,`escalate_to`,`repeat`,`enabled`) VALUES
(1,'紧急告警 5 分钟升级','critical','值班工程师（全部渠道）',5,'值班主管',1,1),
(2,'严重告警 15 分钟升级','major','值班工程师（企微+邮件）',15,'值班主管',1,1),
(3,'一般告警 60 分钟升级','minor','值班工程师（邮件）',60,'值班工程师主管',0,1),
(4,'夜间静默（提示级）','info','静默至次日 08:30 汇总',0,'—',0,1),
(5,'紧急告警 30 分钟无响应电话外呼','critical','值班工程师（企微+短信）',30,'电话语音外呼主管',2,1),
(6,'值班交接未确认升级','major','交接班工程师',120,'运维经理',0,0);

-- ---- 抑制规则 7 ----
INSERT INTO `biz_suppress_rule` (`rule_id`,`rule_name`,`root_type`,`suppress_types`,`scope`,`duration_min`,`priority`,`enabled`,`hit_count`,`rule_desc`) VALUES
(1,'通信中断级联抑制','communication','["low_battery","task","position"]','同设备',30,100,1,17,'设备通信中断期间，抑制其低电量/任务超时/定位漂移告警，恢复后统一补报'),
(2,'充电中抑制低电告警','other','["low_battery"]','同设备（状态=充电中）',0,90,1,42,'已触发回充任务的设备不再重复报低电'),
(3,'OTA 升级窗口抑制','other','["device_fault","communication"]','同设备（OTA running）',0,80,1,8,'升级重启期间的网络/服务告警视为预期行为'),
(4,'维保工单挂起期间抑制','other','["device_fault"]','同设备（工单未闭环）',0,60,0,0,'已建维保工单的故障不重复告警（默认关闭）'),
(5,'定位漂移窗口抑制','position','["position","task"]','同设备（漂移 >5m 恢复后 2min 内）',2,70,1,23,'SLAM 重定位期间的位置/任务轨迹告警视为噪声'),
(6,'告警风暴合并','other','["device_fault","low_battery","communication"]','同设备 5 分钟内超 10 条合并为 1 条',5,85,1,5,'防止同一根因短时间刷屏，合并后展示计数'),
(7,'演练模式全局抑制','other','["device_fault","low_battery","communication","task","position"]','全局（演练模式开启时）',0,99,0,0,'消防/应急演练期间抑制全部业务告警，演练结束自动恢复');

-- ---- AI 判读记录 14 ----
INSERT INTO `biz_ai_inspection` (`record_id`,`device_code`,`nav_name`,`scene`,`result`,`confidence`,`detail`,`image_time`,`model`,`handled`) VALUES
(1,'ROBDOG-002','东排机柜 01 号前','meter','normal',97.2,'UPS-01 输出电压 220.4V，读数正常','2026-10-23 02:03:41','qwen3-vl-8b',1),
(2,'ROBDOG-002','东排机柜 04 号前','thermo','abnormal',93.5,'CAB-E12 交换机区域 41.8℃，超过阈值 30℃，已生成告警','2026-10-23 02:07:52','qwen3-vl-8b',1),
(3,'ROBDOG-002','南排机柜 24 号前','meter','normal',96.1,'电流表 A3 读数 12.6A，正常范围','2026-10-23 02:34:30','qwen3-vl-8b',1),
(4,'JUEYING-X30-001','北门巡逻起点','foreign','abnormal',88.4,'通道内检测到杂物堆放（纸箱×3），建议清理','2026-10-23 14:02:15','qwen3-vl-8b',0),
(5,'ROBDOG-002','东排机柜 12 号前','meter','doubt',71.0,'仪表反光，读数置信度低，已转人工复核','2026-10-23 02:12:08','qwen3-vl-8b',0),
(6,'JUEYING-X30-001','东门巡逻终点','foreign','normal',94.8,'环境正常，无异物','2026-10-23 14:26:50','qwen3-vl-8b',1),
(7,'ROBDOG-001','西走廊 02 号前','meter','normal',95.8,'配电柜 P2 电压表读数 380.2V，正常','2026-10-23 10:11:22','qwen3-vl-8b',1),
(8,'ROBDOG-001','西走廊 05 号前','thermo','abnormal',91.2,'配电柜 P5 母排连接处 52.6℃，超过阈值 45℃，已生成告警','2026-10-23 10:24:05','qwen3-vl-8b',1),
(9,'JUEYING-X30-001','仓库西侧巡检点','foreign','doubt',75.5,'疑似临时堆放物料（托盘×1），无法确认是否备案，转人工','2026-10-23 14:35:40','qwen3-vl-8b',0),
(10,'JUEYING-X30-002','南围栏巡逻点','foreign','normal',92.3,'围栏完好，无破损与异物','2026-10-23 15:02:18','qwen3-vl-8b',1),
(11,'ROBDOG-002','东排机柜 18 号前','meter','normal',97.9,'UPS-02 输入电压 221.0V，读数正常','2026-10-22 02:15:33','qwen3-vl-8b',1),
(12,'ROBDOG-002','南排机柜 08 号前','thermo','normal',98.4,'CAB-S08 环境温度 24.3℃，正常','2026-10-22 02:41:07','qwen3-vl-8b',1),
(13,'JUEYING-X30-001','消防通道东段','foreign','abnormal',89.0,'消防通道被电动车占用（1 辆），存在安全隐患，已生成告警','2026-10-22 14:18:44','qwen3-vl-8b',1),
(14,'PUDU-D5W-001','大厅入口迎宾点','foreign','normal',90.6,'入口地面无积水无障碍物，通行正常','2026-10-23 08:32:50','qwen3-vl-8b',1);

-- ---- AI 模型 3 ----
INSERT INTO `biz_ai_model` (`model_id`,`model_name`,`endpoint`,`scenes`,`status`,`today_calls`,`avg_ms`,`remark`) VALUES
(1,'qwen3-vl-8b（千问3-VL）','http://36.140.161.76:9000/v1/chat/completions','["meter","thermo","foreign"]','online',148,2100,'主模型，巡检图片自动判读'),
(2,'仪表专用微调模型','http://36.140.161.76:9000/v1/chat/completions','["meter"]','standby',0,0,'备选，低置信度时二次判读'),
(3,'异物检测专用模型','http://36.140.161.76:9000/v1/chat/completions','["foreign"]','standby',0,0,'厂区巡逻场景备用，杂物识别率高');

-- ---- Webhook 5 ----
INSERT INTO `biz_webhook` (`hook_id`,`name`,`url`,`events`,`secret`,`status`,`today_pushed`,`last_push_time`,`last_code`) VALUES
(1,'综合安防平台-告警同步','https://security.example.com/api/callback','["alarm.active","alarm.resolved"]','whsec_9f2e...','active',11,'2026-10-23 09:42:21',200),
(2,'WMS-任务状态回传','https://wms.example.com/api/robot/task','["task.started","task.completed","task.failed"]','whsec_71ab...','active',23,'2026-10-23 10:05:33',200),
(3,'运维钉钉群','https://oapi.dingtalk.com/robot/send?access_token=***','["device.offline","ota.failed"]','whsec_c3d8...','paused',0,'2026-10-22 18:40:02',200),
(4,'项目飞书群-日报推送','https://open.feishu.cn/open-apis/bot/v2/hook/***','["task.completed"]','whsec_5e1f...','active',38,'2026-10-23 10:05:35',200),
(5,'BI 数据平台','https://bi.example.com/api/ingest/robot','["task.started","task.completed","task.failed","device.offline"]','whsec_d802...','active',61,'2026-10-23 10:06:01',204);

-- ---- API 密钥 5 ----
INSERT INTO `biz_api_key` (`key_id`,`name`,`ak`,`scope`,`expire_time`,`status`,`last_call_time`,`today_calls`) VALUES
(1,'综合安防平台','ak_sec_7f3a91c2','告警读取 / 设备状态只读','2027-09-01','active','2026-10-23 10:02:11',156),
(2,'WMS 对接','ak_sec_b28e40d5','任务读取 / 任务创建','2027-06-30','active','2026-10-23 10:05:30',89),
(3,'第三方大屏（旧）','ak_sec_old_1029','全部只读','2026-10-01','expired','2026-09-28 14:20:00',0),
(4,'BI 平台','ak_sec_3c9e77a1','运营指标读取 / 任务读取','2028-01-31','active','2026-10-23 09:58:44',212),
(5,'巡检报告导出系统','ak_sec_e6a4b0f8','AI 判读记录读取','2027-03-15','active','2026-10-23 08:05:19',24);

-- ---- 租户 6 ----
INSERT INTO `biz_tenant` (`tenant_id`,`tenant_name`,`tenant_code`,`contact`,`phone`,`device_quota`,`device_used`,`data_scope`,`status`,`expire_time`,`create_time`) VALUES
(1,'默认租户（本部）','default','管理员','138****0000',50,6,'全部场景','enabled','长期','2026-08-01'),
(2,'华东数据中心项目','dc-east','客户-张经理','139****1122',20,3,'数据中心巡检场景','enabled','2027-08-01','2026-09-10'),
(3,'试点营业厅 A','hall-pilot','客户-刘店长','137****5566',5,2,'营业厅服务场景','enabled','2026-12-31','2026-10-05'),
(4,'演示租户','demo','市场部','136****7788',2,0,'只读演示数据','disabled','2026-11-30','2026-10-15'),
(5,'西北厂区项目','factory-nw','客户-马主任','135****3399',10,2,'工业厂区巡检场景','enabled','2027-01-31','2026-10-18'),
(6,'培训环境','training','交付部','133****8866',3,1,'培训专用沙箱数据','enabled','2026-12-31','2026-10-20');
