package com.eraimp.notification.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 告警规则实体
 * 对应数据库 alarm_rule 表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("alarm_rule")
public class AlarmRule extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 规则名称 */
  private String ruleName;

  /** 规则编码 */
  private String ruleCode;

  /** 描述 */
  private String description;

  /** 告警类型（temperature=温度, battery=电量, fault=故障, distance=距离） */
  private String alarmType;

  /** 条件表达式（如 value > 50） */
  private String conditionExpression;

  /** 阈值 */
  private BigDecimal threshold;

  /** 严重级别（info=提示, warning=警告, critical=严重） */
  private String severity;

  /** 是否启用通知（0=否, 1=是） */
  private Integer notificationEnabled;

  /** 状态（active=启用, inactive=停用） */
  private String status;
}
