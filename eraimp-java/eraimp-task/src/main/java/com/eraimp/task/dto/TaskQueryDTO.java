package com.eraimp.task.dto;

import com.eraimp.common.base.PageParam;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 任务查询DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TaskQueryDTO extends PageParam {

  private static final long serialVersionUID = 1L;

  /** 任务名称（模糊查询） */
  private String taskName;

  /** 任务类型 */
  private String taskType;

  /** 状态 */
  private String status;
}
