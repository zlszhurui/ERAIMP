package com.eraimp.map.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 机器人侧地图缓存（biz_robot_map，同步地图数据源） */
@Data
@TableName("biz_robot_map")
public class RobotMap {

  @TableId(type = IdType.AUTO)
  private Long id;

  private String deviceId;
  private String robotMapId;
  private String mapName;
  private String scene;
  private BigDecimal resolution;
  private Integer gridWidth;
  private Integer gridHeight;
  private String versionNo;
  private String versionNote;
  /** 导航点JSON数组 */
  private String navpoints;

  private LocalDateTime createdAt;
}
