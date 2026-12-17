package com.eraimp.device.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 告警规则（alarm_rule，P1 告警引擎匹配用） */
@Data
@TableName("alarm_rule")
public class AlarmRuleLite {

  @TableId(type = IdType.AUTO)
  private Long id;

  private String ruleName;
  private String ruleType;
  private Long deviceId;
  /** 条件JSON {"metric":"soc","op":"lt","threshold":20} */
  private String conditionJson;
  /** info/warning/serious/error */
  private String level;
  private Integer enabled;

  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private Integer isDeleted;
}
