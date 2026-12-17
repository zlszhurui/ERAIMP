package com.eraimp.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

/** IoT 联动策略（biz_iot_policy） */
@Data
@TableName("biz_iot_policy")
public class IotPolicy {

  @TableId(type = IdType.AUTO)
  private Long policyId;

  private String policyName;

  /** 触发条件（属性名避开保留字 trigger，JSON 输出仍为 trigger） */
  @JsonProperty("trigger")
  private String triggerExpr;

  private String actions;
  private String devices;
  private String iotCodes;
  private Integer timeoutSec;
  private Integer enabled;
  private Integer todayTriggers;
}
