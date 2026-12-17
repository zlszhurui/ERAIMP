package com.eraimp.map.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 任务编排-业务对象（biz_bizobj） */
@Data
@TableName("biz_bizobj")
public class OrchestrateBizobj {

  @TableId(type = IdType.AUTO)
  private Long bizId;

  private Long navId;
  private String objCode;
  private String objName;
  /** cabinet/workstation/dock/reception/other */
  private String objType;
  private String remark;

  private LocalDateTime createdAt;
  private Integer isDeleted;
}
