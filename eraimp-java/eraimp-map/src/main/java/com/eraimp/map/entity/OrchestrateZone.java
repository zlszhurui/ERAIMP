package com.eraimp.map.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 任务编排-区域（biz_zone） */
@Data
@TableName("biz_zone")
public class OrchestrateZone {

  @TableId(type = IdType.AUTO)
  private Long zoneId;

  private Long mapId;
  private String zoneName;
  /** normal/forbid/charge/priority */
  private String zoneType;
  private BigDecimal xCoord;
  private BigDecimal yCoord;
  private BigDecimal width;
  private BigDecimal height;

  private LocalDateTime createdAt;
  private Integer isDeleted;
}
