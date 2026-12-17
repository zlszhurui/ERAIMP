package com.eraimp.scheduling.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 调度记录实体（对应数据库 scheduling_record 表）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("scheduling_record")
public class SchedulingRecord extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 任务ID */
  private Long taskId;

  /** 设备ID */
  private Long deviceId;

  /** 总评分（数据库 total_score） */
  @TableField("total_score")
  private BigDecimal totalScore;

  /** 距离评分 */
  @TableField("score_distance")
  private BigDecimal scoreDistance;

  /** 电量评分 */
  @TableField("score_battery")
  private BigDecimal scoreBattery;

  /** 熟练度评分 */
  @TableField("score_proficiency")
  private BigDecimal scoreProficiency;

  /** 负载评分 */
  @TableField("score_load")
  private BigDecimal scoreLoad;

  /** 响应评分 */
  @TableField("score_response")
  private BigDecimal scoreResponse;

  /** 是否被选中 */
  private Boolean selected;

  /** 选择原因 */
  private String reason;

  // ===================== 业务内部辅助字段（不入库） =====================

  /** 总评分别名（兼容 Service 层调用，对应数据库 total_score） */
  @TableField(exist = false)
  private BigDecimal score;

  /** 距离评分别名（兼容 Service 层调用，对应数据库 score_distance） */
  @TableField(exist = false)
  private BigDecimal distanceScore;

  /** 电量评分别名（兼容 Service 层调用，对应数据库 score_battery） */
  @TableField(exist = false)
  private BigDecimal batteryScore;

  /** 负载评分别名（兼容 Service 层调用，对应数据库 score_load） */
  @TableField(exist = false)
  private BigDecimal loadScore;

  /** 优先级评分（数据库无对应列，仅用于内存传递） */
  @TableField(exist = false)
  private BigDecimal priorityScore;

  /** 状态（数据库无对应列，仅用于内存传递） */
  @TableField(exist = false)
  private String status;

  /** 调度时间（数据库无对应列，仅用于内存传递） */
  @TableField(exist = false)
  private LocalDateTime scheduledAt;

  /** 设备名称（关联 biz_device，查询时回填） */
  @TableField(exist = false)
  private String deviceName;

  /** 设备编码（关联 biz_device，查询时回填） */
  @TableField(exist = false)
  private String deviceCode;

  /** 任务编号（关联 task_definition，查询时回填） */
  @TableField(exist = false)
  private String taskCode;
}
