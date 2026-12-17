package com.eraimp.resource.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * 禁行区域响应DTO
 */
@Data
public class RestrictedZoneDTO implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 主键ID */
  private Long id;

  /** 区域名称 */
  private String zoneName;

  /** 区域编码 */
  private String zoneCode;

  /** 描述 */
  private String description;

  /** 区域类型 */
  private String zoneType;

  /** 区域坐标 */
  private String coordinates;

  /** 生效开始时间 */
  private LocalDateTime startTime;

  /** 生效结束时间 */
  private LocalDateTime endTime;

  /** 状态 */
  private String status;

  /** 创建时间 */
  private LocalDateTime createdAt;

  /** 更新时间 */
  private LocalDateTime updatedAt;
}
