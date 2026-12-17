package com.eraimp.notification.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 告警记录实体
 * 对应数据库 alarm_record 表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("alarm_record")
public class AlarmRecord extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 告警规则ID */
  private Long ruleId;

  /** 设备ID */
  private Long deviceId;

  /** 设备编码 */
  private String deviceCode;

  /** 告警类型 */
  private String alarmType;

  /** 告警标题 */
  private String alarmTitle;

  /** 告警内容 */
  private String alarmContent;

  /** 严重级别（info=提示, warning=警告, critical=严重） */
  private String severity;

  /** 状态（pending=待处理, acknowledged=已确认, resolved=已解决） */
  private String status;

  /** 触发时间 */
  private LocalDateTime triggeredAt;

  /** 确认时间 */
  private LocalDateTime acknowledgedAt;

  /** 解决时间 */
  private LocalDateTime resolvedAt;

  /** 确认人 */
  private String acknowledgedBy;

  /** 解决人 */
  private String resolvedBy;
}
