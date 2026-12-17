package com.eraimp.task.dto;

import java.io.Serializable;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.Data;

/**
 * 仿真请求DTO
 */
@Data
public class SimulationRequestDTO implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 任务定义ID */
  @NotNull(message = "任务定义ID不能为空")
  private Long taskDefinitionId;

  /** 起始节点ID */
  @NotBlank(message = "起始节点ID不能为空")
  private String startNodeId;

  /** 结束节点ID */
  @NotBlank(message = "结束节点ID不能为空")
  private String endNodeId;

  /** 设备类型（可选，用于功耗计算） */
  private String deviceType;
}
