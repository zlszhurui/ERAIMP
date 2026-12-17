package com.eraimp.task.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * 任务定义响应DTO
 */
@Data
public class TaskDefinitionDTO implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 主键ID */
  private Long id;

  /** 任务名称 */
  private String taskName;

  /** 任务编码 */
  private String taskCode;

  /** 任务类型 */
  private String taskType;

  /** 任务描述 */
  private String description;

  /** DAG定义（JSON字符串） */
  private String dagJson;

  /** 关联技能ID */
  private Long skillId;

  /** 状态 */
  private String status;

  /** 优先级 */
  private Integer priority;

  /** 超时时间（秒） */
  private Integer timeout;

  /** 重试次数 */
  private Integer retryCount;

  /** 创建时间 */
  private LocalDateTime createdAt;

  /** 更新时间 */
  private LocalDateTime updatedAt;
}
