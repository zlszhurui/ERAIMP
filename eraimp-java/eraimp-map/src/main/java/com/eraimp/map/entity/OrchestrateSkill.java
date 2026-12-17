package com.eraimp.map.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 任务编排-作业动作（biz_skill） */
@Data
@TableName("biz_skill")
public class OrchestrateSkill {

  @TableId(type = IdType.AUTO)
  private Long skillId;

  private String skillCode;
  private String skillName;
  /** photo/thermo/meter/tts/wait/grab */
  private String skillType;
  private String deviceModel;
  private Long estimatedMs;
  private String paramTemplate;

  private LocalDateTime createdAt;
  private Integer isDeleted;
}
