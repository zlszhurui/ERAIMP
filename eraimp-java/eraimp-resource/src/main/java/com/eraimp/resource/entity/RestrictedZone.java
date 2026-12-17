package com.eraimp.resource.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 禁行区域实体
 * 对应数据库 restricted_zone 表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("restricted_zone")
public class RestrictedZone extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 区域名称 */
  private String zoneName;

  /** 区域编码 */
  private String zoneCode;

  /** 描述 */
  private String description;

  /** 区域类型（permanent=永久, temporary=临时） */
  private String zoneType;

  /** 区域坐标（JSON字符串，多边形顶点） */
  private String coordinates;

  /** 生效开始时间 */
  private LocalDateTime startTime;

  /** 生效结束时间 */
  private LocalDateTime endTime;

  /** 状态（active=启用, inactive=停用） */
  private String status;
}
