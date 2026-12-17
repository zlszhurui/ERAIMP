package com.eraimp.device.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

/** 电子围栏（biz_fence） */
@Data
@TableName("biz_fence")
public class Fence {

  @TableId(type = IdType.AUTO)
  private Long fenceId;

  private String fenceName;
  private String mapName;
  private String shape;
  private BigDecimal x;
  private BigDecimal y;
  private BigDecimal width;
  private BigDecimal height;
  private String timePolicy;
  /** estop/reroute/alarm */
  private String action;
  private String devices;
  private Integer enabled;
  private Integer todayEvents;

  /** 说明（属性名避开保留字 desc，JSON 输出仍为 desc） */
  @JsonProperty("desc")
  private String fenceDesc;
}
