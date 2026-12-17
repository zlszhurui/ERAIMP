package com.eraimp.notification.dto;

import com.eraimp.common.base.PageParam;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 告警查询DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AlarmQueryDTO extends PageParam {

  private static final long serialVersionUID = 1L;

  /** 告警类型 */
  private String alarmType;

  /** 级别（页面语义 critical/major/minor/info） */
  private String level;

  /** 严重级别（落库语义 error/serious/warning/info） */
  private String severity;

  /** 状态 */
  private String status;

  /** 设备ID */
  private Long deviceId;
}
