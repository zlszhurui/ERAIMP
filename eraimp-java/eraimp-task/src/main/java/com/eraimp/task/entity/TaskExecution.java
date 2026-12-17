package com.eraimp.task.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 任务执行记录实体
 * 对应数据库 task_execution 表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("task_execution")
public class TaskExecution extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 任务定义ID */
  private Long taskDefinitionId;

  /** 设备ID */
  private Long deviceId;

  /** 执行状态（pending=待执行, running=执行中, success=成功, failed=失败） */
  private String status;

  /** 开始时间 */
  private LocalDateTime startTime;

  /** 结束时间 */
  private LocalDateTime endTime;

  /** 执行结果（JSON字符串） */
  private String resultJson;

  /** 错误信息 */
  private String errorMessage;
}
