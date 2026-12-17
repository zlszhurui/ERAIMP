package com.eraimp.map.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 地图点位实体
 * 对应数据库 map_point 表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("map_point")
public class MapPoint extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 地图ID */
  private Long mapId;

  /** 点位名称 */
  private String pointName;

  /** 点位编码 */
  private String pointCode;

  /** 点位类型（charging=充电, pickup=取货, delivery=送货, parking=停车） */
  private String pointType;

  /** X坐标 */
  private BigDecimal x;

  /** Y坐标 */
  private BigDecimal y;

  /** 描述 */
  private String description;
}
