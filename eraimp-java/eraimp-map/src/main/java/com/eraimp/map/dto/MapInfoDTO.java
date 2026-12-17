package com.eraimp.map.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 地图信息响应DTO
 */
@Data
public class MapInfoDTO implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 主键ID */
  private Long id;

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

  /** 分辨率 */
  private BigDecimal resolution;

  /** 地图宽度 */
  private BigDecimal width;

  /** 地图高度 */
  private BigDecimal height;

  /** 原点X坐标 */
  private BigDecimal originX;

  /** 原点Y坐标 */
  private BigDecimal originY;

  /** 状态 */
  private String status;

  /** 关联设备ID */
  private Long deviceId;

  /** 创建时间 */
  private LocalDateTime createdAt;

  /** 更新时间 */
  private LocalDateTime updatedAt;

  /** 点位列表 */
  private List<MapPointDTO> points;
}
