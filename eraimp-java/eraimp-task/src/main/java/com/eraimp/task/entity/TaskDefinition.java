package com.eraimp.task.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 任务定义实体
 * 对应数据库 task_definition 表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("task_definition")
public class TaskDefinition extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 任务名称 */
  private String taskName;

  /** 任务编码 */
  private String taskCode;

  /** 任务类型（delivery=配送, patrol=巡检, transport=运输） */
  private String taskType;

  /** 任务描述 */
  private String description;

  /** DAG定义（JSON字符串，包含节点和边） */
  private String dagJson;

  /** 关联技能ID */
  private Long skillId;

  /** 状态（draft=草稿, published=已发布, archived=已归档） */
  private String status;

  /** 优先级 */
  private Integer priority;

  /** 超时时间（秒） */
  private Integer timeout;

  /** 重试次数 */
  private Integer retryCount;
}
