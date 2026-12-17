package com.eraimp.task.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 回充策略（biz_charge_policy） */
@Data
@TableName("biz_charge_policy")
public class ChargePolicy {

  @TableId(type = IdType.AUTO)
  private Long policyId;

  private String deviceCode;
  private String deviceName;
  private Integer lowSoc;
  private Integer resumeSoc;
  private String dockCode;
  /** nearest/serial/priority */
  private String queueMode;
  private Integer rejectBelow;
  private Integer enabled;
}
