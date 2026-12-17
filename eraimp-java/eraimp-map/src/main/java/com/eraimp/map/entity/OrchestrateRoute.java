package com.eraimp.map.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 任务编排-路线（biz_route） */
@Data
@TableName("biz_route")
public class OrchestrateRoute {

  @TableId(type = IdType.AUTO)
  private Long routeId;

  private Long mapId;
  private String routeCode;
  private String routeName;
  /** patrol/delivery/escort/return/custom */
  private String routeType;
  private BigDecimal totalDistance;
  private Long expectedMs;

  private LocalDateTime createdAt;
  private Integer isDeleted;
}
