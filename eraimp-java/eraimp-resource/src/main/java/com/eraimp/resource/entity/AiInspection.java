package com.eraimp.resource.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/** AI 巡检判读记录（biz_ai_inspection） */
@Data
@TableName("biz_ai_inspection")
public class AiInspection {

  @TableId(type = IdType.AUTO)
  private Long recordId;

  private String deviceCode;
  private String navName;
  /** meter/thermo/foreign */
  private String scene;
  /** normal/abnormal/doubt */
  private String result;
  private BigDecimal confidence;
  private String detail;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private LocalDateTime imageTime;

  private String model;
  private Integer handled;
}
