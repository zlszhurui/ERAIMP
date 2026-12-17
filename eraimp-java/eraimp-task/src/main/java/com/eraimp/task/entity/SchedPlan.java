package com.eraimp.task.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/** 定时计划（biz_sched_plan） */
@Data
@TableName("biz_sched_plan")
public class SchedPlan {

  @TableId(type = IdType.AUTO)
  private Long planId;

  private String planName;
  private String taskTemplate;
  private String cron;
  private String cronLabel;
  private String deviceScope;
  private String routeName;
  private Integer conflictCheck;
  private Integer holidaySkip;
  private Integer enabled;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private LocalDateTime lastRunTime;

  /** success/failed/skipped */
  private String lastRunResult;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private LocalDateTime nextRunTime;
}
