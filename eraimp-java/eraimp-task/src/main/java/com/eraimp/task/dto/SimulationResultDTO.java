package com.eraimp.task.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

/**
 * 仿真结果DTO
 */
@Data
public class SimulationResultDTO implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 仿真记录ID */
  private Long id;

  /** 任务定义ID */
  private Long taskDefinitionId;

  /** 路径节点序列 */
  private List<String> path;

  /** 总路径距离（米） */
  private BigDecimal totalDistance;

  /** 总时间（秒） */
  private BigDecimal totalTime;

  /** 总功耗（瓦时） */
  private BigDecimal totalPower;

  /** 仿真状态 */
  private String status;
}
