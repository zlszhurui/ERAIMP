package com.eraimp.resource.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * 路径资源响应DTO
 */
@Data
public class PathResourceDTO implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 主键ID */
  private Long id;

  /** 路径名称 */
  private String pathName;

  /** 路径编码 */
  private String pathCode;

  /** 描述 */
  private String description;

  /** 起点坐标 */
  private String startPoint;

  /** 终点坐标 */
  private String endPoint;

  /** 路径数据 */
  private String pathJson;

  /** 路径总距离（米） */
  private BigDecimal distance;

  /** 预计耗时（秒） */
  private Integer estimatedTime;

  /** 路径类型 */
  private String pathType;

  /** 状态 */
  private String status;

  /** 创建时间 */
  private LocalDateTime createdAt;

  /** 更新时间 */
  private LocalDateTime updatedAt;
}
