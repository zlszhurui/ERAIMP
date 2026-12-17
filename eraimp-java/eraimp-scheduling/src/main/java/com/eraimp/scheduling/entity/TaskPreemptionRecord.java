package com.eraimp.scheduling.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 任务抢占记录实体
 * 对应数据库 task_preemption_record 表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("task_preemption_record")
public class TaskPreemptionRecord extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 任务ID */
  private Long taskId;

  /** 设备ID */
  private Long deviceId;

  /** 抢占类型（higher_priority=高优先级抢占, device_fault=设备故障抢占） */
  private String preemptionType;

  /** 抢占原因 */
  private String reason;

  /** 抢占时间 */
  private LocalDateTime preemptedAt;
}
