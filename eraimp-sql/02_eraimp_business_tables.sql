-- ============================================================
-- ERAIMP 业务配置库 DDL
-- 数据库: eraimp
-- MySQL 5.7.26 兼容
-- 20 张表：设备/地图/任务/技能/调度配置/资源库/算法管理
-- ============================================================

USE eraimp;

-- ============================================================
-- 1. 设备相关表 (6张)
-- ============================================================

CREATE TABLE product (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_code    VARCHAR(64) NOT NULL COMMENT '产品编码',
    product_name    VARCHAR(128) NOT NULL COMMENT '产品名称',
    brand           VARCHAR(64) COMMENT '品牌',
    model           VARCHAR(64) COMMENT '型号',
    device_type     VARCHAR(32) NOT NULL COMMENT '设备类型',
    default_config  JSON COMMENT '默认配置参数',
    protocol_specs  JSON COMMENT '协议规格',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_product_code (product_code),
    INDEX idx_product_type (device_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品表(同型号设备抽象)';

CREATE TABLE device (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_code         VARCHAR(64) NOT NULL COMMENT '设备编码',
    device_name         VARCHAR(128) NOT NULL COMMENT '设备名称',
    device_type         VARCHAR(32) NOT NULL COMMENT '机器人/无人机/摄像头/传感器',
    sub_type            VARCHAR(32) COMMENT '巡检/导览/机器狗等',
    brand               VARCHAR(64) COMMENT '品牌',
    model               VARCHAR(64) COMMENT '型号',
    serial_number       VARCHAR(64) COMMENT '序列号',
    area_id             BIGINT COMMENT '所属区域ID',
    ip_address          VARCHAR(45) COMMENT 'IP地址',
    port                INT COMMENT '端口',
    protocol_type       VARCHAR(32) COMMENT 'Modbus/MQTT/HTTP/TCP/UDP/OPC UA',
    auth_config         JSON COMMENT '认证配置(加密存储)',
    status              VARCHAR(16) NOT NULL DEFAULT 'offline' COMMENT 'online/offline/fault/maintenance',
    fault_code          VARCHAR(64) COMMENT '故障代码',
    battery_level       DECIMAL(5,2) COMMENT '剩余电量百分比',
    task_status         VARCHAR(32) COMMENT '任务状态',
    product_id          BIGINT COMMENT '关联产品ID',
    install_time        DATETIME COMMENT '安装时间',
    responsible_person  VARCHAR(64) COMMENT '责任人',
    created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_device_code (device_code),
    INDEX idx_device_type (device_type),
    INDEX idx_device_status (status),
    INDEX idx_device_area (area_id),
    INDEX idx_device_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备表';

CREATE TABLE device_mount_relation (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_device_id    BIGINT NOT NULL COMMENT '主设备ID',
    child_device_id     BIGINT NOT NULL COMMENT '挂载设备ID',
    mount_position      VARCHAR(64) COMMENT '挂载位置',
    created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_mount (parent_device_id, child_device_id),
    INDEX idx_mount_parent (parent_device_id),
    INDEX idx_mount_child (child_device_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备挂载关系表';

CREATE TABLE protocol_plugin (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    protocol_type   VARCHAR(32) NOT NULL COMMENT '协议类型',
    plugin_name     VARCHAR(128) NOT NULL COMMENT '插件名称',
    plugin_version  VARCHAR(32) COMMENT '插件版本',
    plugin_class    VARCHAR(256) NOT NULL COMMENT '适配器实现类',
    config_template JSON COMMENT '配置参数模板',
    status          VARCHAR(16) NOT NULL DEFAULT 'active',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_protocol_type (protocol_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='协议适配插件表';

CREATE TABLE physics_model_config (
    id                          BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_type                 VARCHAR(32) NOT NULL,
    max_speed                   DECIMAL(8,2) COMMENT '最大速度 m/s',
    power_consumption_move      DECIMAL(8,4) COMMENT '移动功耗 Wh/m',
    power_consumption_idle      DECIMAL(8,4) COMMENT '待机功耗 Wh/h',
    power_consumption_action    DECIMAL(8,4) COMMENT '作业功耗 Wh/次',
    detection_duration          DECIMAL(8,2) COMMENT '检测耗时 秒/点',
    ground_friction             DECIMAL(5,2) COMMENT '地面摩擦系数',
    wind_resistance             DECIMAL(5,2) COMMENT '风阻系数',
    battery_capacity            DECIMAL(8,2) COMMENT '电池容量 Wh',
    created_at                  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_physics_type (device_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物理模型参数表';

-- ============================================================
-- 2. 地图相关表 (5张)
-- ============================================================

CREATE TABLE map (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    map_name        VARCHAR(128) NOT NULL COMMENT '地图名称',
    map_type        VARCHAR(32) NOT NULL COMMENT 'GIS/2D/3D/point_cloud/lidar',
    scene_type      VARCHAR(32) COMMENT 'indoor/outdoor',
    width           DECIMAL(10,2) COMMENT '地图宽度',
    height          DECIMAL(10,2) COMMENT '地图高度',
    resolution      DECIMAL(10,4) COMMENT '分辨率(米/像素)',
    origin          JSON COMMENT '原点坐标 {x, y, theta}',
    file_path       VARCHAR(512) COMMENT '地图文件路径',
    version         INT NOT NULL DEFAULT 1 COMMENT '版本号',
    status          VARCHAR(16) NOT NULL DEFAULT 'active',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_map_type (map_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地图表';

CREATE TABLE map_point (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    map_id          BIGINT NOT NULL COMMENT '地图ID',
    point_code      VARCHAR(64) NOT NULL COMMENT '点位编码',
    point_name      VARCHAR(128) COMMENT '点位名称',
    point_type      VARCHAR(32) COMMENT 'inspection/guide/obstacle/charging',
    coordinate_x    DECIMAL(12,6) NOT NULL COMMENT 'X坐标',
    coordinate_y    DECIMAL(12,6) NOT NULL COMMENT 'Y坐标',
    coordinate_z    DECIMAL(12,6) COMMENT 'Z坐标',
    orientation     JSON COMMENT '朝向 {yaw, pitch, roll}',
    metadata        JSON COMMENT '扩展信息',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_map_point_code (map_id, point_code),
    INDEX idx_map_point_map (map_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地图点位表';

CREATE TABLE map_area (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    map_id          BIGINT NOT NULL COMMENT '地图ID',
    area_name       VARCHAR(128) NOT NULL COMMENT '区域名称',
    area_type       VARCHAR(32) COMMENT 'inspection/guide/restricted',
    boundary        POLYGON NOT NULL COMMENT '区域边界多边形',
    color           VARCHAR(16) COMMENT '显示颜色',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    SPATIAL INDEX idx_area_boundary (boundary),
    INDEX idx_map_area_map (map_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地图区域表';

CREATE TABLE map_device_relation (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    map_id          BIGINT NOT NULL,
    device_id       BIGINT NOT NULL,
    is_primary      TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否为主地图',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_map_device (map_id, device_id),
    INDEX idx_mapdev_device (device_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地图设备关联表';

CREATE TABLE map_version_history (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    map_id          BIGINT NOT NULL,
    version         INT NOT NULL COMMENT '版本号',
    snapshot_data   JSON NOT NULL COMMENT '完整地图快照',
    operator        VARCHAR(64) COMMENT '操作人',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_mapver_map (map_id, version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地图版本历史表';

-- ============================================================
-- 3. 任务相关表 (3张)
-- ============================================================

CREATE TABLE skill (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    skill_code          VARCHAR(64) NOT NULL COMMENT '技能编码',
    skill_name           VARCHAR(128) NOT NULL COMMENT '技能名称',
    skill_type          VARCHAR(32) NOT NULL COMMENT 'movement/detection/control/interaction',
    device_type         VARCHAR(32) COMMENT '适用设备类型',
    description         TEXT COMMENT '描述',
    param_schema        JSON NOT NULL COMMENT '参数定义Schema',
    execution_handler   VARCHAR(256) COMMENT '处理器类名',
    icon                VARCHAR(128) COMMENT '图标',
    is_custom           TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否自定义技能',
    status              VARCHAR(16) NOT NULL DEFAULT 'active',
    created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_skill_code (skill_code),
    INDEX idx_skill_type (skill_type, device_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='原子技能表';

CREATE TABLE task_definition (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_code       VARCHAR(64) NOT NULL COMMENT '任务编码',
    task_name       VARCHAR(128) NOT NULL COMMENT '任务名称',
    description     TEXT COMMENT '任务描述',
    dag_graph       JSON NOT NULL COMMENT 'DAG图结构(节点+边+逻辑)',
    scene_type      VARCHAR(32) COMMENT 'data_center/business_hall/industrial',
    department_id   BIGINT COMMENT '所属部门',
    status          VARCHAR(16) NOT NULL DEFAULT 'draft' COMMENT 'draft/published/archived',
    created_by      VARCHAR(64) COMMENT '创建人',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_task_code (task_code),
    INDEX idx_task_scene (scene_type, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务定义表';

CREATE TABLE task_template (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    template_name       VARCHAR(128) NOT NULL COMMENT '模板名称',
    template_code       VARCHAR(64) NOT NULL COMMENT '模板编码',
    description         TEXT COMMENT '模板描述',
    dag_graph           JSON NOT NULL COMMENT 'DAG图结构',
    scene_type          VARCHAR(32) COMMENT '场景类型',
    department_id       BIGINT COMMENT '所属部门(权限隔离)',
    param_overridable   JSON COMMENT '可覆盖参数定义',
    version             VARCHAR(32) COMMENT '模板版本',
    status              VARCHAR(16) NOT NULL DEFAULT 'active',
    created_by          VARCHAR(64) COMMENT '创建人',
    created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_template_code (template_code),
    INDEX idx_template_scene (scene_type, status, department_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务模板表';

-- ============================================================
-- 4. 调度配置表 (1张, 运行记录在eraimp_log库)
-- ============================================================

CREATE TABLE scheduling_weight_config (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_name             VARCHAR(128) COMMENT '配置名称',
    weight_distance         DECIMAL(5,2) NOT NULL DEFAULT 20.00 COMMENT '距离权重%',
    weight_battery          DECIMAL(5,2) NOT NULL DEFAULT 20.00 COMMENT '电量权重%',
    weight_proficiency      DECIMAL(5,2) NOT NULL DEFAULT 20.00 COMMENT '熟练度权重%',
    weight_load             DECIMAL(5,2) NOT NULL DEFAULT 20.00 COMMENT '负载率权重%',
    weight_response         DECIMAL(5,2) NOT NULL DEFAULT 20.00 COMMENT '响应速度权重%',
    is_template             TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否模板',
    scene_type              VARCHAR(32) COMMENT '场景类型',
    created_at              DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_weight_scene (scene_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调度权重配置表';

-- ============================================================
-- 5. 资源库表 (6张)
-- ============================================================

CREATE TABLE path_resource (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    path_code       VARCHAR(64) NOT NULL COMMENT '路径编码',
    path_name       VARCHAR(128) NOT NULL COMMENT '路径名称',
    scene_type      VARCHAR(32) COMMENT 'indoor/outdoor',
    path_data       JSON NOT NULL COMMENT '路径点序列 [{x,y,z},...]',
    total_length    DECIMAL(10,2) COMMENT '总长度(米)',
    estimated_time  DECIMAL(10,2) COMMENT '预计耗时(秒)',
    map_id          BIGINT COMMENT '关联地图ID',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_path_code (path_code),
    INDEX idx_path_map (map_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='路径资源表';

CREATE TABLE restricted_zone (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    zone_code       VARCHAR(64) NOT NULL COMMENT '禁行区域编码',
    zone_name       VARCHAR(128) NOT NULL COMMENT '禁行区域名称',
    boundary        POLYGON NOT NULL COMMENT '区域多边形',
    is_universal    TINYINT(1) NOT NULL DEFAULT 1 COMMENT '1=通用禁行 0=按设备指定',
    effective_start DATETIME COMMENT '生效开始时间',
    effective_end    DATETIME COMMENT '生效结束时间',
    is_recurring    TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否周期性生效',
    recurring_rule  JSON COMMENT '周期规则',
    map_id          BIGINT COMMENT '关联地图ID',
    reason          VARCHAR(256) COMMENT '禁行原因',
    status          VARCHAR(16) NOT NULL DEFAULT 'active',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_zone_code (zone_code),
    SPATIAL INDEX idx_zone_boundary (boundary),
    INDEX idx_zone_map (map_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='禁行区域表';

CREATE TABLE restricted_zone_device (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    zone_id         BIGINT NOT NULL,
    device_id       BIGINT NOT NULL,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_zone_device (zone_id, device_id),
    INDEX idx_rzd_zone (zone_id),
    INDEX idx_rzd_device (device_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='禁行区域设备关联表';

CREATE TABLE point_resource (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    point_code      VARCHAR(64) NOT NULL COMMENT '点位编码',
    point_name       VARCHAR(128) NOT NULL COMMENT '点位名称',
    point_type      VARCHAR(32) COMMENT 'inspection/guide/charging/checkpoint',
    coordinate_x    DECIMAL(12,6) NOT NULL,
    coordinate_y    DECIMAL(12,6) NOT NULL,
    coordinate_z    DECIMAL(12,6),
    map_id          BIGINT COMMENT '关联地图ID',
    scene_type      VARCHAR(32) COMMENT 'indoor/outdoor',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_point_code (point_code),
    INDEX idx_point_map (map_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点位资源表';

CREATE TABLE point_device_binding (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    point_id        BIGINT NOT NULL,
    device_id       BIGINT NOT NULL,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_point_device (point_id, device_id),
    INDEX idx_pdb_point (point_id),
    INDEX idx_pdb_device (device_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点位设备绑定表';

CREATE TABLE point_action_config (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    point_id        BIGINT NOT NULL COMMENT '点位ID',
    skill_id        BIGINT NOT NULL COMMENT '关联的原子技能ID',
    params          JSON COMMENT '动作参数',
    execution_order INT COMMENT '执行顺序',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_action_point (point_id, execution_order),
    INDEX idx_action_skill (skill_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点位动作配置表';

-- ============================================================
-- 6. 算法管理表 (1张, 部署记录在eraimp_log库)
-- ============================================================

CREATE TABLE algorithm_model (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    algo_code       VARCHAR(64) NOT NULL COMMENT '算法编码',
    algo_name       VARCHAR(128) NOT NULL COMMENT '算法名称',
    algo_category   VARCHAR(32) COMMENT 'person_safety/equipment/environment',
    algo_type       VARCHAR(32) COMMENT 'detection/classification/ocr/segmentation',
    model_file_path VARCHAR(512) COMMENT '模型文件路径(MinIO)',
    model_format    VARCHAR(16) COMMENT 'onnx/trt/pytorch',
    input_schema    JSON COMMENT '输入定义',
    output_schema   JSON COMMENT '输出定义',
    accuracy        DECIMAL(5,2) COMMENT '准确率%',
    latency_ms      INT COMMENT '推理延迟(毫秒)',
    version         VARCHAR(32) COMMENT '版本号',
    status          VARCHAR(16) NOT NULL DEFAULT 'uploaded' COMMENT 'uploaded/testing/deployed/undeployed',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_algo_code (algo_code),
    INDEX idx_algo_category (algo_category, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='算法模型表';
