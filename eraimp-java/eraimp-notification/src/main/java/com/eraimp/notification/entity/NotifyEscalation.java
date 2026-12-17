package com.eraimp.notification.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

/** 告警通知升级规则（biz_notify_escalation） */
@Data
@TableName("biz_notify_escalation")
public class NotifyEscalation {

  @TableId(type = IdType.AUTO)
  private Long escId;

  private String name;
  /** critical/major/minor */
  private String matchLevel;
  private String firstNotify;
  private Integer timeoutMin;
  private String escalateTo;
  /** 属性名避开保留字 repeat，JSON 输出仍为 repeat */
  @JsonProperty("repeat")
  @TableField("`repeat`")
  private Integer repeatCycle;
  private Integer enabled;
}
