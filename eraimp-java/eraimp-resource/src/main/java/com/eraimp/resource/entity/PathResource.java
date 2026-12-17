package com.eraimp.resource.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 路径资源实体
 * 对应数据库 path_resource 表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("path_resource")
public class PathResource extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 路径名称 */
  private String pathName;

  /** 路径编码 */
  private String pathCode;

  /** 描述 */
  private String description;

  /** 起点坐标（JSON字符串） */
  private String startPoint;

  /** 终点坐标（JSON字符串） */
  private String endPoint;

  /** 路径数据（JSON字符串，坐标点序列） */
  private String pathJson;

  /** 路径总距离（米） */
  private BigDecimal distance;

  /** 预计耗时（秒） */
  private Integer estimatedTime;

  /** 路径类型（indoor=室内, outdoor=室外, mixed=混合） */
  private String pathType;

  /** 状态（active=启用, inactive=停用） */
  private String status;
}
