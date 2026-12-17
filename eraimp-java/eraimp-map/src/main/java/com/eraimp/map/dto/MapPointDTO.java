package com.eraimp.map.dto;

import java.io.Serializable;
import java.math.BigDecimal;

import lombok.Data;

/**
 * 地图点位DTO
 */
@Data
public class MapPointDTO implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 主键ID */
  private Long id;

  /** 地图ID */
  private Long mapId;

  /** 点位名称 */
  private String pointName;

  /** 点位编码 */
  private String pointCode;

  /** 点位类型 */
  private String pointType;

  /** X坐标 */
  private BigDecimal x;

  /** Y坐标 */
  private BigDecimal y;

  /** 描述 */
  private String description;
}
