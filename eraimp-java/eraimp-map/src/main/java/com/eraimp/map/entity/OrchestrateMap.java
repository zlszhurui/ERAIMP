package com.eraimp.map.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 任务编排-地图（biz_map） */
@Data
@TableName("biz_map")
public class OrchestrateMap {

  @TableId(type = IdType.AUTO)
  private Long mapId;

  private String mapName;
  private String scene;
  private BigDecimal resolution;
  private BigDecimal originX;
  private BigDecimal originY;
  private BigDecimal originTheta;
  private Integer gridWidth;
  private Integer gridHeight;
  private String versionNo;
  private String versionNote;

  /** 来源机器人地图ID（同步时写入） */
  private String robotMapId;

  private LocalDateTime createdAt;
  private Integer isDeleted;
}
