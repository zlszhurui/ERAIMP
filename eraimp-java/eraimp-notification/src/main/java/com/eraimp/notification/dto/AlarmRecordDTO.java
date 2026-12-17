package com.eraimp.notification.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/**
 * 告警记录DTO（对齐告警列表页字段）
 */
@Data
public class AlarmRecordDTO implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 主键ID */
  private Long id;

  /** 告警标题 */
  private String title;

  /** 告警类型 */
  private String alarmType;

  /** 级别（critical/major/minor/info，页面语义） */
  private String level;

  /** 设备名称 */
  private String deviceName;

  /** 状态（active/acknowledged/resolved） */
  private String status;

  /** 触发时间 */
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private java.time.LocalDateTime triggerTime;

  /** 告警内容 */
  private String content;
}
