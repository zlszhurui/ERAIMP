package com.eraimp.device.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/** 维保工单（biz_maint_order） */
@Data
@TableName("biz_maint_order")
public class MaintOrder {

  @TableId(type = IdType.AUTO)
  private Long orderId;

  private String orderNo;
  private String deviceCode;
  private String deviceName;
  private String faultType;
  private String priority;
  /** alarm/inspection */
  private String source;
  /** pending/processing/closed */
  private String status;
  private String reporter;
  private String handler;
  private String description;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private LocalDateTime createTime;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private LocalDateTime finishTime;
}
