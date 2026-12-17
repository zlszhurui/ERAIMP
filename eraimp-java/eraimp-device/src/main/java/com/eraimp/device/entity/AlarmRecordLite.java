package com.eraimp.device.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 告警记录（alarm_record，P1 告警落库用） */
@Data
@TableName("alarm_record")
public class AlarmRecordLite {

  @TableId(type = IdType.AUTO)
  private Long id;

  private Long ruleId;
  private Long deviceId;
  private String deviceCode;
  private String alarmType;
  /** info/warning/serious/error（表列 severity） */
  @TableField("severity")
  private String level;
  @TableField("alarm_title")
  private String title;
  @TableField("alarm_content")
  private String content;
  private String location;
  private BigDecimal value;
  private BigDecimal threshold;
  private String imageUrl;
  /** active/acknowledged/resolved */
  private String status;
  private String acknowledgedBy;
  private LocalDateTime acknowledgedAt;
  private LocalDateTime resolvedAt;
  private LocalDateTime triggeredAt;
  private LocalDateTime createdAt;
}
