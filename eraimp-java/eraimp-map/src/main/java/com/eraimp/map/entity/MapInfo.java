package com.eraimp.map.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 地图信息实体
 * 对应数据库 map_info 表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("map_info")
public class MapInfo extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 地图名称 */
  private String mapName;

  /** 地图编码 */
  private String mapCode;

  /** 描述 */
  private String description;

  /** 版本号 */
  private String version;

  /** 地图文件路径 */
  private String filePath;

  /** 文件大小（字节） */
  private Long fileSize;

  /** 分辨率（米/像素） */
  private BigDecimal resolution;

  /** 地图宽度（像素） */
  private BigDecimal width;

  /** 地图高度（像素） */
  private BigDecimal height;

  /** 原点X坐标 */
  private BigDecimal originX;

  /** 原点Y坐标 */
  private BigDecimal originY;

  /** 状态（active=启用, inactive=停用） */
  private String status;

  /** 关联设备ID */
  private Long deviceId;
}
