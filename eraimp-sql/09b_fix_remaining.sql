USE eraimp;

-- task_definition: add missing updated_by and is_deleted
ALTER TABLE task_definition ADD COLUMN updated_by VARCHAR(64) DEFAULT NULL COMMENT '更新人' AFTER created_by;
ALTER TABLE task_definition ADD COLUMN is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';

-- map_point: rename coordinate_x -> x, coordinate_y -> y
ALTER TABLE map_point CHANGE COLUMN coordinate_x x DECIMAL(10,2) NOT NULL COMMENT 'X坐标';
ALTER TABLE map_point CHANGE COLUMN coordinate_y y DECIMAL(10,2) NOT NULL COMMENT 'Y坐标';
ALTER TABLE map_point ADD COLUMN description VARCHAR(256) DEFAULT NULL COMMENT '描述';
ALTER TABLE map_point ADD COLUMN updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;
ALTER TABLE map_point ADD COLUMN is_deleted TINYINT NOT NULL DEFAULT 0;

-- path_resource: add missing columns
ALTER TABLE path_resource ADD COLUMN path_type VARCHAR(32) DEFAULT NULL COMMENT '路径类型';
ALTER TABLE path_resource ADD COLUMN status VARCHAR(16) NOT NULL DEFAULT 'active' COMMENT '状态';
ALTER TABLE path_resource ADD COLUMN updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;
ALTER TABLE path_resource ADD COLUMN is_deleted TINYINT NOT NULL DEFAULT 0;

-- restricted_zone: rename and add columns
ALTER TABLE restricted_zone CHANGE COLUMN boundary coordinates TEXT NOT NULL COMMENT '区域坐标JSON';
ALTER TABLE restricted_zone CHANGE COLUMN effective_start start_time DATETIME DEFAULT NULL COMMENT '生效开始时间';
ALTER TABLE restricted_zone CHANGE COLUMN effective_end end_time DATETIME DEFAULT NULL COMMENT '生效结束时间';
ALTER TABLE restricted_zone ADD COLUMN description VARCHAR(512) DEFAULT NULL COMMENT '描述' AFTER zone_name;
ALTER TABLE restricted_zone ADD COLUMN zone_type VARCHAR(32) DEFAULT NULL COMMENT '区域类型';
ALTER TABLE restricted_zone ADD COLUMN created_by VARCHAR(64) DEFAULT NULL COMMENT '创建人';
ALTER TABLE restricted_zone ADD COLUMN updated_by VARCHAR(64) DEFAULT NULL COMMENT '更新人';
ALTER TABLE restricted_zone ADD COLUMN updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;
ALTER TABLE restricted_zone ADD COLUMN is_deleted TINYINT NOT NULL DEFAULT 0;

-- scheduling_weight: add entity-matching columns
ALTER TABLE scheduling_weight ADD COLUMN weight_name VARCHAR(128) DEFAULT NULL COMMENT '权重名称';
ALTER TABLE scheduling_weight ADD COLUMN weight_type VARCHAR(32) DEFAULT NULL COMMENT '权重类型';
ALTER TABLE scheduling_weight ADD COLUMN weight_value DECIMAL(5,2) DEFAULT NULL COMMENT '权重值';
ALTER TABLE scheduling_weight ADD COLUMN description VARCHAR(512) DEFAULT NULL COMMENT '描述';
ALTER TABLE scheduling_weight ADD COLUMN status VARCHAR(16) DEFAULT 'active' COMMENT '状态';
ALTER TABLE scheduling_weight ADD COLUMN created_by VARCHAR(64) DEFAULT NULL COMMENT '创建人';
ALTER TABLE scheduling_weight ADD COLUMN updated_by VARCHAR(64) DEFAULT NULL COMMENT '更新人';
UPDATE scheduling_weight SET weight_name = config_name WHERE weight_name IS NULL;

-- alarm_record: rename and add columns
ALTER TABLE alarm_record CHANGE COLUMN level severity VARCHAR(16) NOT NULL COMMENT '严重级别';
ALTER TABLE alarm_record CHANGE COLUMN title alarm_title VARCHAR(256) NOT NULL COMMENT '告警标题';
ALTER TABLE alarm_record CHANGE COLUMN content alarm_content TEXT DEFAULT NULL COMMENT '告警内容';
ALTER TABLE alarm_record ADD COLUMN triggered_at DATETIME DEFAULT NULL COMMENT '触发时间';
ALTER TABLE alarm_record ADD COLUMN resolved_by VARCHAR(64) DEFAULT NULL COMMENT '解决人';
ALTER TABLE alarm_record ADD COLUMN updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;
ALTER TABLE alarm_record ADD COLUMN created_by VARCHAR(64) DEFAULT NULL COMMENT '创建人';
ALTER TABLE alarm_record ADD COLUMN updated_by VARCHAR(64) DEFAULT NULL COMMENT '更新人';
ALTER TABLE alarm_record ADD COLUMN is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';
UPDATE alarm_record SET triggered_at = created_at WHERE triggered_at IS NULL;

-- alarm_rule: add entity-matching columns
ALTER TABLE alarm_rule ADD COLUMN rule_code VARCHAR(64) DEFAULT NULL COMMENT '规则编码' AFTER rule_name;
ALTER TABLE alarm_rule ADD COLUMN description VARCHAR(512) DEFAULT NULL COMMENT '描述' AFTER rule_code;
ALTER TABLE alarm_rule ADD COLUMN alarm_type VARCHAR(32) DEFAULT NULL COMMENT '告警类型';
ALTER TABLE alarm_rule ADD COLUMN condition_expression TEXT DEFAULT NULL COMMENT '条件表达式';
ALTER TABLE alarm_rule ADD COLUMN threshold DECIMAL(10,2) DEFAULT NULL COMMENT '阈值';
ALTER TABLE alarm_rule ADD COLUMN severity VARCHAR(16) DEFAULT 'warning' COMMENT '严重级别';
ALTER TABLE alarm_rule ADD COLUMN notification_enabled TINYINT DEFAULT 1 COMMENT '是否启用通知';
ALTER TABLE alarm_rule ADD COLUMN status VARCHAR(16) DEFAULT 'active' COMMENT '状态';
ALTER TABLE alarm_rule ADD COLUMN created_by VARCHAR(64) DEFAULT NULL COMMENT '创建人';
ALTER TABLE alarm_rule ADD COLUMN updated_by VARCHAR(64) DEFAULT NULL COMMENT '更新人';
UPDATE alarm_rule SET alarm_type = rule_type WHERE alarm_type IS NULL;
UPDATE alarm_rule SET condition_expression = condition_json WHERE condition_expression IS NULL;
UPDATE alarm_rule SET severity = level;
UPDATE alarm_rule SET notification_enabled = enabled WHERE notification_enabled IS NULL;

-- notification_config: add entity-matching columns
ALTER TABLE notification_config ADD COLUMN config_name VARCHAR(128) DEFAULT NULL COMMENT '配置名称' AFTER channel;
ALTER TABLE notification_config ADD COLUMN notification_type VARCHAR(32) DEFAULT NULL COMMENT '通知类型' AFTER config_name;
ALTER TABLE notification_config ADD COLUMN recipient VARCHAR(256) DEFAULT NULL COMMENT '接收者' AFTER notification_type;
ALTER TABLE notification_config ADD COLUMN description VARCHAR(512) DEFAULT NULL COMMENT '描述' AFTER recipient;
ALTER TABLE notification_config ADD COLUMN created_by VARCHAR(64) DEFAULT NULL COMMENT '创建人';
ALTER TABLE notification_config ADD COLUMN updated_by VARCHAR(64) DEFAULT NULL COMMENT '更新人';
UPDATE notification_config SET config_name = channel WHERE config_name IS NULL;
UPDATE notification_config SET notification_type = channel WHERE notification_type IS NULL;
