package com.eraimp.task.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/** 任务审批（biz_approval） */
@Data
@TableName("biz_approval")
public class Approval {

  @TableId(type = IdType.AUTO)
  private Long approvalId;

  private String taskName;
  private String taskType;
  /** low/medium/high */
  private String riskLevel;
  private String applicant;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private LocalDateTime applyTime;

  private String reason;
  /** pending/approved/rejected */
  private String status;
  private String approver;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private LocalDateTime decideTime;

  private String opinion;
}
