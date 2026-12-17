package com.eraimp.notification.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

/** 告警抑制规则（biz_suppress_rule） */
@Data
@TableName("biz_suppress_rule")
public class SuppressRule {

  @TableId(type = IdType.AUTO)
  private Long ruleId;

  private String ruleName;
  /** 根因告警类型 */
  private String rootType;
  /** 抑制的衍生告警类型（JSON 数组字符串） */
  private String suppressTypes;
  private String scope;
  private Integer durationMin;
  private Integer priority;
  private Integer enabled;
  private Integer hitCount;

  /** 说明（属性名避开保留字 desc，JSON 输出仍为 desc） */
  @JsonProperty("desc")
  private String ruleDesc;
}
