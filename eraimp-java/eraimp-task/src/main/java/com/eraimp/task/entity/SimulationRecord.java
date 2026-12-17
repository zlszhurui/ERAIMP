package com.eraimp.task.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 仿真记录实体
 * 对应数据库 simulation_record 表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("simulation_record")
public class SimulationRecord extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 任务定义ID */
  private Long taskDefinitionId;

  /** 起始节点ID */
  private String startNodeId;

  /** 结束节点ID */
  private String endNodeId;

  /** 路径（JSON字符串，节点ID序列） */
  private String pathJson;

  /** 总路径距离（米） */
  private BigDecimal totalDistance;

  /** 总时间（秒） */
  private BigDecimal totalTime;

  /** 总功耗（瓦时） */
  private BigDecimal totalPower;

  /** 仿真状态（running=进行中, completed=完成, failed=失败） */
  private String status;

  /** 仿真结果（JSON字符串） */
  private String resultJson;
}
