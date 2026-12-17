package com.eraimp.map.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 任务编排-导航点（biz_navpoint） */
@Data
@TableName("biz_navpoint")
public class OrchestrateNavpoint {

  @TableId(type = IdType.AUTO)
  private Long navId;

  private Long mapId;
  private Long zoneId;
  private String navCode;
  private String navName;
  private BigDecimal xCoord;
  private BigDecimal yCoord;
  private BigDecimal theta;
  /** waypoint/goal/dock */
  private String poiType;

  private LocalDateTime createdAt;
  private Integer isDeleted;
}
