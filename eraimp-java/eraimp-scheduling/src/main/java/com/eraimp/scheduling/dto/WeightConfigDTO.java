package com.eraimp.scheduling.dto;

import java.io.Serializable;
import java.math.BigDecimal;

import lombok.Data;

/**
 * 权重配置DTO
 */
@Data
public class WeightConfigDTO implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 主键ID */
  private Long id;

  /** 权重名称 */
  private String weightName;

  /** 权重类型 */
  private String weightType;

  /** 权重值 */
  private BigDecimal weightValue;

  /** 描述 */
  private String description;

  /** 状态 */
  private String status;
}
