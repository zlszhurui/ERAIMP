package com.eraimp.notification.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * 告警规则DTO
 */
@Data
public class AlarmRuleDTO implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 主键ID */
  private Long id;

  /** 规则名称 */
  private String ruleName;

  /** 规则编码 */
  private String ruleCode;

  /** 描述 */
  private String description;

  /** 告警类型 */
  private String alarmType;

  /** 条件表达式 */
  private String conditionExpression;

  /** 阈值 */
  private BigDecimal threshold;

  /** 严重级别 */
  private String severity;

  /** 是否启用通知 */
  private Integer notificationEnabled;

  /** 状态 */
  private String status;

  /** 创建时间 */
  private LocalDateTime createdAt;

  /** 更新时间 */
  private LocalDateTime updatedAt;
}
