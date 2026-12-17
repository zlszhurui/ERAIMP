package com.eraimp.device.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 轨迹采样点（biz_track_point） */
@Data
@TableName("biz_track_point")
public class TrackPoint {

  @TableId(type = IdType.AUTO)
  private Long id;

  private String deviceCode;
  private String mapName;
  private BigDecimal x;
  private BigDecimal y;
  private Integer soc;
  private BigDecimal speed;
  private LocalDateTime createdAt;
}
