package com.eraimp.device.entity;

import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/** 维保备件（biz_maint_part） */
@Data
@TableName("biz_maint_part")
public class MaintPart {

  @TableId(type = IdType.AUTO)
  private Long partId;

  private String partCode;
  private String partName;
  private String spec;
  private Integer stock;
  private Integer safetyStock;
  private String unit;
  private String supplier;

  @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Shanghai")
  private LocalDate lastInTime;
}
