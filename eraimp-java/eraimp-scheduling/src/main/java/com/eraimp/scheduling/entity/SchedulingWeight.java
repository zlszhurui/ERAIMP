package com.eraimp.scheduling.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 调度权重配置实体
 * 对应数据库 scheduling_weight 表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("scheduling_weight")
public class SchedulingWeight extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 权重名称 */
  private String weightName;

  /** 权重类型（distance=距离, battery=电量, load=负载, priority=优先级, availability=可用性） */
  private String weightType;

  /** 权重值（0.0-1.0） */
  private BigDecimal weightValue;

  /** 描述 */
  private String description;

  /** 状态（active=启用, inactive=停用） */
  private String status;
}
