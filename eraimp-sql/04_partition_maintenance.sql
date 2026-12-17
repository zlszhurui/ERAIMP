-- ============================================================
-- ERAIMP 分区维护存储过程
-- 数据库: eraimp_log
-- MySQL 5.7.26 兼容
--
-- 功能:
--   1. sp_create_next_partition: 为指定表创建未来月份的分区
--   2. sp_drop_old_partitions: 删除超过保留期的旧分区
--
-- 使用方式:
--   -- 创建未来3个月的分区
--   CALL sp_create_next_partition('device_snapshot', 3);
--   -- 清理超过3个月的旧分区
--   CALL sp_drop_old_partitions('device_snapshot', 3);
--
-- 建议通过 MySQL Event 或外部 crontab 每月1号执行
-- ============================================================

USE eraimp_log;

-- 开启事件调度器 (仅一次)
SET GLOBAL event_scheduler = ON;

DELIMITER //

-- ============================================================
-- 存储过程1: 创建未来N个月的分区
-- 将 p_max 分区拆分, 创建新的月份分区
-- ============================================================
CREATE PROCEDURE sp_create_next_partition(
    IN p_table_name VARCHAR(64),
    IN p_months_ahead INT
)
BEGIN
    DECLARE i INT DEFAULT 0;
    DECLARE v_year INT;
    DECLARE v_month INT;
    DECLARE v_partition_name VARCHAR(20);
    DECLARE v_less_than INT;
    DECLARE v_sql TEXT;

    WHILE i < p_months_ahead DO
        -- 计算目标年月 (从下个月开始)
        SET v_year = YEAR(CURDATE() + INTERVAL (i + 1) MONTH);
        SET v_month = MONTH(CURDATE() + INTERVAL (i + 1) MONTH);
        SET v_partition_name = CONCAT('p', v_year, LPAD(v_month, 2, '0'));
        SET v_less_than = v_year * 100 + v_month;

        -- 检查分区是否已存在
        SET v_sql = CONCAT(
            'ALTER TABLE ', p_table_name,
            ' REORGANIZE PARTITION p_max INTO (',
            'PARTITION ', v_partition_name, ' VALUES LESS THAN (', v_less_than, '),',
            'PARTITION p_max VALUES LESS THAN MAXVALUE)'
        );

        SET @sql = v_sql;
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;

        SET i = i + 1;
    END WHILE;
END //

-- ============================================================
-- 存储过程2: 删除超过保留期的旧分区
-- 保留最近 N 个月的分区, 更早的分区直接DROP
-- ============================================================
CREATE PROCEDURE sp_drop_old_partitions(
    IN p_table_name VARCHAR(64),
    IN p_keep_months INT
)
BEGIN
    DECLARE v_done INT DEFAULT 0;
    DECLARE v_partition_name VARCHAR(64);
    DECLARE v_keep_threshold INT;
    DECLARE v_sql TEXT;

    -- 游标: 查询所有非 p_max 的分区
    DECLARE partition_cursor CURSOR FOR
        SELECT PARTITION_NAME
        FROM INFORMATION_SCHEMA.PARTITIONS
        WHERE TABLE_SCHEMA = 'eraimp_log'
          AND TABLE_NAME = p_table_name
          AND PARTITION_NAME != 'p_max'
          AND PARTITION_NAME REGEXP '^p[0-9]{6}$'
          AND CAST(SUBSTRING(PARTITION_NAME, 2) AS UNSIGNED) <
              (YEAR(CURDATE() - INTERVAL p_keep_months MONTH) * 100
               + MONTH(CURDATE() - INTERVAL p_keep_months MONTH));

    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = 1;

    -- 计算保留阈值年月 (如 keep_months=3, 当前2026-09, 阈值=202606)
    SET v_keep_threshold = (YEAR(CURDATE() - INTERVAL p_keep_months MONTH) * 100
                           + MONTH(CURDATE() - INTERVAL p_keep_months MONTH));

    OPEN partition_cursor;

    read_loop: LOOP
        FETCH partition_cursor INTO v_partition_name;
        IF v_done = 1 THEN
            LEAVE read_loop;
        END IF;

        -- 删除旧分区 (数据直接释放, 不产生binlog DELETE压力)
        SET v_sql = CONCAT('ALTER TABLE ', p_table_name,
                          ' DROP PARTITION ', v_partition_name);
        SET @sql = v_sql;
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END LOOP;

    CLOSE partition_cursor;
END //

-- ============================================================
-- 存储过程3: 批量维护所有分区表
-- 一次调用, 为所有10张分区表创建未来分区 + 清理旧分区
-- ============================================================
CREATE PROCEDURE sp_maintain_all_partitions(
    IN p_months_ahead INT,
    IN p_keep_months INT
)
BEGIN
    -- 为每张分区表创建未来分区
    CALL sp_create_next_partition('device_snapshot', p_months_ahead);
    CALL sp_create_next_partition('device_command_history', p_months_ahead);
    CALL sp_create_next_partition('task_execution', p_months_ahead);
    CALL sp_create_next_partition('scheduling_record', p_months_ahead);
    CALL sp_create_next_partition('task_preemption_record', p_months_ahead);
    CALL sp_create_next_partition('simulation_record', p_months_ahead);
    CALL sp_create_next_partition('simulation_risk', p_months_ahead);
    CALL sp_create_next_partition('decision_trace', p_months_ahead);
    CALL sp_create_next_partition('alarm_record', p_months_ahead);
    CALL sp_create_next_partition('audit_log', p_months_ahead);

    -- 清理旧分区 (不同表保留期不同)
    CALL sp_drop_old_partitions('device_snapshot', 3);        -- 快照保留3个月
    CALL sp_drop_old_partitions('device_command_history', 6);  -- 指令记录保留6个月
    CALL sp_drop_old_partitions('task_execution', 6);          -- 任务记录保留6个月
    CALL sp_drop_old_partitions('scheduling_record', 6);      -- 调度记录保留6个月
    CALL sp_drop_old_partitions('task_preemption_record', 6); -- 抢占记录保留6个月
    CALL sp_drop_old_partitions('simulation_record', 3);      -- 仿真记录保留3个月
    CALL sp_drop_old_partitions('simulation_risk', 3);        -- 风险记录保留3个月
    CALL sp_drop_old_partitions('decision_trace', 3);         -- 决策溯源保留3个月
    CALL sp_drop_old_partitions('alarm_record', 12);          -- 告警保留12个月
    CALL sp_drop_old_partitions('audit_log', 12);             -- 审计日志保留12个月
END //

DELIMITER ;

-- ============================================================
-- MySQL Event: 每月1号凌晨2点自动执行分区维护
-- ============================================================
CREATE EVENT ev_partition_maintenance
    ON SCHEDULE EVERY 1 MONTH
    STARTS TIMESTAMP(DATE_FORMAT(DATE_ADD(CURDATE(), INTERVAL 1 MONTH), '%Y-%m-01 02:00:00'))
    ON COMPLETION PRESERVE
    DO
        CALL sp_maintain_all_partitions(3, 12);
