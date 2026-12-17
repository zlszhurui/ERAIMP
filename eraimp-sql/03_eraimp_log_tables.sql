-- ============================================================
-- ERAIMP 运行历史库 DDL
-- 数据库: eraimp_log
-- MySQL 5.7.26 兼容
-- 11 张表：快照/控制记录/任务执行/调度记录/仿真/决策溯源/审计日志等
--
-- 分区策略：RANGE PARTITION BY YEAR(created_at)*100+MONTH(created_at)
--   - 大表按月分区，查询自动分区裁剪
--   - 清理旧数据用 ALTER TABLE ... DROP PARTITION (无binlog压力)
--   - MySQL 5.7 要求分区列必须在主键中，故用复合主键 (id, created_at)
--
-- 初始分区：2026年9月-12月 + 2027年1月-3月
-- 后续由分区维护存储过程自动创建
-- ============================================================

USE eraimp_log;

-- ============================================================
-- 1. 设备快照表 (按月分区, 保留3个月)
-- ============================================================
CREATE TABLE device_snapshot (
    id                  BIGINT NOT NULL AUTO_INCREMENT,
    device_id           BIGINT NOT NULL COMMENT '设备ID',
    snapshot_type       VARCHAR(32) NOT NULL COMMENT 'timed/manual/on_demand',
    position_x          DECIMAL(12,6) COMMENT 'X坐标',
    position_y          DECIMAL(12,6) COMMENT 'Y坐标',
    position_z          DECIMAL(12,6) COMMENT 'Z坐标',
    battery_level       DECIMAL(5,2) COMMENT '剩余电量%',
    task_status         VARCHAR(32) COMMENT '当前任务状态',
    cpu_usage           DECIMAL(5,2) COMMENT 'CPU使用率%',
    memory_usage        DECIMAL(5,2) COMMENT '内存使用率%',
    temperature         DECIMAL(6,2) COMMENT '设备温度℃',
    error_codes         JSON COMMENT '错误码列表',
    extra_data          JSON COMMENT '扩展快照数据',
    created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id, created_at),
    INDEX idx_snapshot_device (device_id),
    INDEX idx_snapshot_device_time (device_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备快照表'
PARTITION BY RANGE (YEAR(created_at) * 100 + MONTH(created_at)) (
    PARTITION p202609 VALUES LESS THAN (202610),
    PARTITION p202610 VALUES LESS THAN (202611),
    PARTITION p202611 VALUES LESS THAN (202612),
    PARTITION p202612 VALUES LESS THAN (202701),
    PARTITION p202701 VALUES LESS THAN (202702),
    PARTITION p202702 VALUES LESS THAN (202703),
    PARTITION p202703 VALUES LESS THAN (202704),
    PARTITION p_max VALUES LESS THAN MAXVALUE
);

-- ============================================================
-- 2. 设备控制指令历史表 (按月分区, 保留6个月)
-- ============================================================
CREATE TABLE device_command_history (
    id                  BIGINT NOT NULL AUTO_INCREMENT,
    device_id           BIGINT NOT NULL COMMENT '设备ID',
    command             VARCHAR(64) NOT NULL COMMENT '指令',
    params              JSON COMMENT '指令参数',
    source              VARCHAR(32) NOT NULL COMMENT 'manual/task/scheduling/nlp/simulation',
    source_ref_id       BIGINT COMMENT '来源引用ID(任务ID/调度ID)',
    status              VARCHAR(16) NOT NULL COMMENT 'sent/success/failed/timeout',
    error_message       TEXT COMMENT '错误信息',
    response_data       JSON COMMENT '设备响应数据',
    latency_ms          INT COMMENT '指令到ACK的延迟(毫秒)',
    operator            VARCHAR(64) COMMENT '操作人',
    created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id, created_at),
    INDEX idx_cmd_device (device_id),
    INDEX idx_cmd_device_time (device_id, created_at),
    INDEX idx_cmd_source (source, source_ref_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备控制指令历史表'
PARTITION BY RANGE (YEAR(created_at) * 100 + MONTH(created_at)) (
    PARTITION p202609 VALUES LESS THAN (202610),
    PARTITION p202610 VALUES LESS THAN (202611),
    PARTITION p202611 VALUES LESS THAN (202612),
    PARTITION p202612 VALUES LESS THAN (202701),
    PARTITION p202701 VALUES LESS THAN (202702),
    PARTITION p202702 VALUES LESS THAN (202703),
    PARTITION p202703 VALUES LESS THAN (202704),
    PARTITION p_max VALUES LESS THAN MAXVALUE
);

-- ============================================================
-- 3. 任务执行记录表 (按月分区, 保留6个月)
-- ============================================================
CREATE TABLE task_execution (
    id                  BIGINT NOT NULL AUTO_INCREMENT,
    task_code           VARCHAR(64) NOT NULL COMMENT '任务编码',
    task_name           VARCHAR(128) COMMENT '任务名称',
    task_type           VARCHAR(32) NOT NULL COMMENT 'generative/template/manual',
    device_id           BIGINT NOT NULL COMMENT '执行设备ID',
    dag_snapshot        JSON COMMENT 'DAG执行快照',
    start_time          DATETIME COMMENT '开始时间',
    end_time            DATETIME COMMENT '结束时间',
    duration_seconds    INT COMMENT '执行耗时(秒)',
    progress            DECIMAL(5,2) DEFAULT 0 COMMENT '完成进度%',
    current_node        VARCHAR(128) COMMENT '当前执行节点',
    status              VARCHAR(16) NOT NULL DEFAULT 'pending' COMMENT 'pending/running/paused/completed/failed/cancelled',
    result              JSON COMMENT '执行结果数据',
    error_message       TEXT COMMENT '错误信息',
    preemption_count    INT DEFAULT 0 COMMENT '被抢占次数',
    triggered_by        VARCHAR(32) COMMENT 'cron/manual/nlp/scheduling',
    created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id, created_at),
    INDEX idx_exec_task (task_code),
    INDEX idx_exec_device (device_id),
    INDEX idx_exec_status_time (status, created_at),
    INDEX idx_exec_device_time (device_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务执行记录表'
PARTITION BY RANGE (YEAR(created_at) * 100 + MONTH(created_at)) (
    PARTITION p202609 VALUES LESS THAN (202610),
    PARTITION p202610 VALUES LESS THAN (202611),
    PARTITION p202611 VALUES LESS THAN (202612),
    PARTITION p202612 VALUES LESS THAN (202701),
    PARTITION p202701 VALUES LESS THAN (202702),
    PARTITION p202702 VALUES LESS THAN (202703),
    PARTITION p202703 VALUES LESS THAN (202704),
    PARTITION p_max VALUES LESS THAN MAXVALUE
);

-- ============================================================
-- 4. 调度记录表 (按月分区, 保留6个月)
-- ============================================================
CREATE TABLE scheduling_record (
    id                  BIGINT NOT NULL AUTO_INCREMENT,
    task_id             BIGINT NOT NULL COMMENT '任务执行ID',
    device_id           BIGINT NOT NULL COMMENT '被调度设备ID',
    total_score         DECIMAL(6,2) COMMENT '综合评分',
    score_details       JSON COMMENT '各因子得分明细',
    is_selected         TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否选中',
    selection_reason    VARCHAR(512) COMMENT '选择理由',
    weight_config_id    BIGINT COMMENT '权重配置ID',
    created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id, created_at),
    INDEX idx_sched_task (task_id),
    INDEX idx_sched_device (device_id),
    INDEX idx_sched_time (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调度记录表'
PARTITION BY RANGE (YEAR(created_at) * 100 + MONTH(created_at)) (
    PARTITION p202609 VALUES LESS THAN (202610),
    PARTITION p202610 VALUES LESS THAN (202611),
    PARTITION p202611 VALUES LESS THAN (202612),
    PARTITION p202612 VALUES LESS THAN (202701),
    PARTITION p202701 VALUES LESS THAN (202702),
    PARTITION p202702 VALUES LESS THAN (202703),
    PARTITION p202703 VALUES LESS THAN (202704),
    PARTITION p_max VALUES LESS THAN MAXVALUE
);

-- ============================================================
-- 5. 任务抢占记录表 (按月分区, 保留6个月)
-- ============================================================
CREATE TABLE task_preemption_record (
    id                  BIGINT NOT NULL AUTO_INCREMENT,
    high_task_id        BIGINT NOT NULL COMMENT '高优先级任务ID',
    low_task_id         BIGINT NOT NULL COMMENT '被抢占任务ID',
    device_id           BIGINT NOT NULL COMMENT '设备ID',
    progress_snapshot   JSON COMMENT '进度快照(序列化执行状态)',
    preempted_at        DATETIME COMMENT '抢占时间',
    resumed_at          DATETIME COMMENT '恢复时间',
    status              VARCHAR(16) NOT NULL DEFAULT 'preempted' COMMENT 'preempted/resumed/completed',
    notified_person     VARCHAR(64) COMMENT '已通知的责任人',
    created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id, created_at),
    INDEX idx_preempt_device (device_id),
    INDEX idx_preempt_low_task (low_task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务抢占记录表'
PARTITION BY RANGE (YEAR(created_at) * 100 + MONTH(created_at)) (
    PARTITION p202609 VALUES LESS THAN (202610),
    PARTITION p202610 VALUES LESS THAN (202611),
    PARTITION p202611 VALUES LESS THAN (202612),
    PARTITION p202612 VALUES LESS THAN (202701),
    PARTITION p202701 VALUES LESS THAN (202702),
    PARTITION p202702 VALUES LESS THAN (202703),
    PARTITION p202703 VALUES LESS THAN (202704),
    PARTITION p_max VALUES LESS THAN MAXVALUE
);

-- ============================================================
-- 6. 仿真记录表 (按月分区, 保留3个月)
-- ============================================================
CREATE TABLE simulation_record (
    id                  BIGINT NOT NULL AUTO_INCREMENT,
    task_id             BIGINT NOT NULL COMMENT '任务ID',
    device_id           BIGINT NOT NULL COMMENT '设备ID',
    speed               INT COMMENT '倍速',
    total_time          DECIMAL(10,2) COMMENT '仿真总耗时(秒)',
    total_power         DECIMAL(10,4) COMMENT '总功耗(Wh)',
    remaining_battery   DECIMAL(5,2) COMMENT '剩余电量%',
    return_power_needed DECIMAL(10,4) COMMENT '返程所需电量(Wh)',
    feasibility         VARCHAR(16) COMMENT 'feasible/needs_optimization/infeasible',
    report_data         JSON COMMENT '仿真报告数据',
    created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id, created_at),
    INDEX idx_sim_task (task_id),
    INDEX idx_sim_device (device_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仿真记录表'
PARTITION BY RANGE (YEAR(created_at) * 100 + MONTH(created_at)) (
    PARTITION p202609 VALUES LESS THAN (202610),
    PARTITION p202610 VALUES LESS THAN (202611),
    PARTITION p202611 VALUES LESS THAN (202612),
    PARTITION p202612 VALUES LESS THAN (202701),
    PARTITION p202701 VALUES LESS THAN (202702),
    PARTITION p202702 VALUES LESS THAN (202703),
    PARTITION p202703 VALUES LESS THAN (202704),
    PARTITION p_max VALUES LESS THAN MAXVALUE
);

-- ============================================================
-- 7. 仿真风险表 (按月分区, 保留3个月)
-- ============================================================
CREATE TABLE simulation_risk (
    id                  BIGINT NOT NULL AUTO_INCREMENT,
    simulation_id       BIGINT NOT NULL COMMENT '仿真ID',
    risk_level          VARCHAR(16) NOT NULL COMMENT 'warning/serious/error',
    risk_type           VARCHAR(32) NOT NULL COMMENT 'restricted_area/low_battery/path_conflict/no_permission',
    description         VARCHAR(512) COMMENT '风险描述',
    location_x          DECIMAL(12,6) COMMENT '风险位置X',
    location_y          DECIMAL(12,6) COMMENT '风险位置Y',
    suggestion          VARCHAR(512) COMMENT '优化建议',
    created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id, created_at),
    INDEX idx_risk_sim (simulation_id),
    INDEX idx_risk_level_type (risk_level, risk_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仿真风险记录表'
PARTITION BY RANGE (YEAR(created_at) * 100 + MONTH(created_at)) (
    PARTITION p202609 VALUES LESS THAN (202610),
    PARTITION p202610 VALUES LESS THAN (202611),
    PARTITION p202611 VALUES LESS THAN (202612),
    PARTITION p202612 VALUES LESS THAN (202701),
    PARTITION p202701 VALUES LESS THAN (202702),
    PARTITION p202702 VALUES LESS THAN (202703),
    PARTITION p202703 VALUES LESS THAN (202704),
    PARTITION p_max VALUES LESS THAN MAXVALUE
);

-- ============================================================
-- 8. 决策溯源表 (按月分区, 保留3个月)
-- ============================================================
CREATE TABLE decision_trace (
    id                  BIGINT NOT NULL AUTO_INCREMENT,
    trace_code          VARCHAR(64) NOT NULL COMMENT '溯源编码',
    pipeline_id         BIGINT NOT NULL COMMENT '规则管线ID',
    node_id             VARCHAR(128) COMMENT '节点ID',
    node_type           VARCHAR(32) COMMENT 'algorithm/data_source/logic_gate/action',
    input_data          JSON COMMENT '节点输入',
    output_data         JSON COMMENT '节点输出',
    confidence          DECIMAL(5,4) COMMENT '置信度',
    execution_time_ms   INT COMMENT '执行耗时(毫秒)',
    error_message       TEXT COMMENT '错误信息',
    created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id, created_at),
    INDEX idx_trace_code (trace_code),
    INDEX idx_trace_pipeline (pipeline_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='决策溯源记录表'
PARTITION BY RANGE (YEAR(created_at) * 100 + MONTH(created_at)) (
    PARTITION p202609 VALUES LESS THAN (202610),
    PARTITION p202610 VALUES LESS THAN (202611),
    PARTITION p202611 VALUES LESS THAN (202612),
    PARTITION p202612 VALUES LESS THAN (202701),
    PARTITION p202701 VALUES LESS THAN (202702),
    PARTITION p202702 VALUES LESS THAN (202703),
    PARTITION p202703 VALUES LESS THAN (202704),
    PARTITION p_max VALUES LESS THAN MAXVALUE
);

-- ============================================================
-- 9. 告警记录表 (按月分区, 保留12个月)
-- ============================================================
CREATE TABLE alarm_record (
    id                  BIGINT NOT NULL AUTO_INCREMENT,
    alarm_code          VARCHAR(64) NOT NULL COMMENT '告警编码',
    alarm_level        VARCHAR(16) NOT NULL COMMENT 'info/warning/serious/emergency',
    alarm_type          VARCHAR(64) NOT NULL COMMENT 'temperature/fire/intrusion/device_offline/sensor_anomaly',
    device_id           BIGINT COMMENT '关联设备ID',
    location            VARCHAR(256) COMMENT '告警位置描述',
    location_x          DECIMAL(12,6) COMMENT '位置X',
    location_y          DECIMAL(12,6) COMMENT '位置Y',
    value               DECIMAL(10,2) COMMENT '触发值',
    threshold           DECIMAL(10,2) COMMENT '阈值',
    unit                VARCHAR(32) COMMENT '单位',
    image_url           VARCHAR(512) COMMENT '截图URL',
    status              VARCHAR(16) NOT NULL DEFAULT 'active' COMMENT 'active/acknowledged/resolved',
    acknowledged_by     VARCHAR(64) COMMENT '确认人',
    acknowledged_at     DATETIME COMMENT '确认时间',
    resolved_at         DATETIME COMMENT '解决时间',
    resolved_by         VARCHAR(64) COMMENT '解决人',
    resolution_note     TEXT COMMENT '处理备注',
    created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id, created_at),
    INDEX idx_alarm_device (device_id),
    INDEX idx_alarm_level_status (alarm_level, status),
    INDEX idx_alarm_type_time (alarm_type, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='告警记录表'
PARTITION BY RANGE (YEAR(created_at) * 100 + MONTH(created_at)) (
    PARTITION p202609 VALUES LESS THAN (202610),
    PARTITION p202610 VALUES LESS THAN (202611),
    PARTITION p202611 VALUES LESS THAN (202612),
    PARTITION p202612 VALUES LESS THAN (202701),
    PARTITION p202701 VALUES LESS THAN (202702),
    PARTITION p202702 VALUES LESS THAN (202703),
    PARTITION p202703 VALUES LESS THAN (202704),
    PARTITION p_max VALUES LESS THAN MAXVALUE
);

-- ============================================================
-- 10. 审计日志表 (按月分区, 保留12个月)
-- ============================================================
CREATE TABLE audit_log (
    id                  BIGINT NOT NULL AUTO_INCREMENT,
    user_id             BIGINT COMMENT '操作用户ID',
    username            VARCHAR(64) COMMENT '用户名',
    action              VARCHAR(32) NOT NULL COMMENT 'create/update/delete/login/logout/export',
    resource_type      VARCHAR(32) NOT NULL COMMENT 'device/task/map/algorithm/config',
    resource_id         VARCHAR(64) COMMENT '资源ID',
    resource_name       VARCHAR(256) COMMENT '资源名称',
    operation_detail    JSON COMMENT '操作详情(变更前/变更后)',
    request_method     VARCHAR(8) COMMENT 'HTTP方法',
    request_url        VARCHAR(512) COMMENT '请求URL',
    request_params     JSON COMMENT '请求参数',
    ip_address         VARCHAR(45) COMMENT '客户端IP',
    user_agent         VARCHAR(512) COMMENT 'User-Agent',
    trace_id           VARCHAR(64) COMMENT '链路追踪ID',
    created_at         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id, created_at),
    INDEX idx_audit_user (user_id, created_at),
    INDEX idx_audit_resource (resource_type, resource_id),
    INDEX idx_audit_action (action, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审计日志表'
PARTITION BY RANGE (YEAR(created_at) * 100 + MONTH(created_at)) (
    PARTITION p202609 VALUES LESS THAN (202610),
    PARTITION p202610 VALUES LESS THAN (202611),
    PARTITION p202611 VALUES LESS THAN (202612),
    PARTITION p202612 VALUES LESS THAN (202701),
    PARTITION p202701 VALUES LESS THAN (202702),
    PARTITION p202702 VALUES LESS THAN (202703),
    PARTITION p202703 VALUES LESS THAN (202704),
    PARTITION p_max VALUES LESS THAN MAXVALUE
);

-- ============================================================
-- 11. 算法部署记录表 (不分区, 行数有限)
-- ============================================================
CREATE TABLE algorithm_deployment (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    algorithm_id        BIGINT NOT NULL COMMENT '算法ID',
    version             VARCHAR(32) NOT NULL COMMENT '版本号',
    deploy_target       VARCHAR(128) NOT NULL COMMENT '部署目标 gpu-node-01',
    deploy_config       JSON COMMENT '部署配置',
    gpu_usage           VARCHAR(128) COMMENT 'GPU占用',
    status              VARCHAR(16) NOT NULL DEFAULT 'pending' COMMENT 'pending/running/failed/stopped',
    deployed_at         DATETIME COMMENT '部署时间',
    undeployed_at       DATETIME COMMENT '下线时间',
    created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_deploy_algo (algorithm_id),
    INDEX idx_deploy_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='算法部署记录表';
