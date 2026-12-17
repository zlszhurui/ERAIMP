package com.eraimp.scheduling.dto;

import java.io.Serializable;
import java.math.BigDecimal;

import lombok.Data;

/**
 * 设备评分DTO
 */
@Data
public class DeviceScoreDTO implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 设备ID */
  private Long deviceId;

  /** 总评分 */
  private BigDecimal score;

  /** 距离评分 */
  private BigDecimal distanceScore;

  /** 电量评分 */
  private BigDecimal batteryScore;

  /** 负载评分 */
  private BigDecimal loadScore;

  /** 优先级评分 */
  private BigDecimal priorityScore;

  /** 推荐结果（recommended=推荐, not_recommended=不推荐） */
  private String recommendation;
}
