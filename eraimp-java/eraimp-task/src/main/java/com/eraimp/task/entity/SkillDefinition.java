package com.eraimp.task.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 技能定义实体
 * 对应数据库 skill_definition 表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("skill_definition")
public class SkillDefinition extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 技能名称 */
  private String skillName;

  /** 技能编码 */
  private String skillCode;

  /** 描述 */
  private String description;

  /** 技能类型 */
  private String skillType;

  /** 配置（JSON字符串） */
  private String configJson;

  /** 状态（active=启用, inactive=停用） */
  private String status;
}
