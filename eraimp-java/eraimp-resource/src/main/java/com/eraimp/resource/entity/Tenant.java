package com.eraimp.resource.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 租户（biz_tenant） */
@Data
@TableName("biz_tenant")
public class Tenant {

  @TableId(type = IdType.AUTO)
  private Long tenantId;

  private String tenantName;
  private String tenantCode;
  private String contact;
  private String phone;
  private Integer deviceQuota;
  private Integer deviceUsed;
  private String dataScope;
  /** enabled/disabled */
  private String status;
  private String expireTime;
  private String createTime;
}
