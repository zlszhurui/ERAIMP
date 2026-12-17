package com.eraimp.map.dto;

import com.eraimp.common.base.PageParam;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 地图查询DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MapQueryDTO extends PageParam {

  private static final long serialVersionUID = 1L;

  /** 地图名称（模糊查询） */
  private String mapName;

  /** 状态 */
  private String status;

  /** 设备ID */
  private Long deviceId;
}
