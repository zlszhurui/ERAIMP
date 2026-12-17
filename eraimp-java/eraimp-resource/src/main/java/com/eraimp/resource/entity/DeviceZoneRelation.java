package com.eraimp.resource.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备-禁行区域关联实体
 * 对应数据库 device_zone_relation 表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("device_zone_relation")
public class DeviceZoneRelation extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 设备ID */
  private Long deviceId;

  /** 禁行区域ID */
  private Long zoneId;

  /** 关联类型（forbidden=禁止, restricted=限制, allowed=允许） */
  private String relationType;
}
