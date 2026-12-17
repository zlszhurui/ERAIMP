package com.eraimp.task.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 任务模板实体
 * 对应数据库 task_template 表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("task_template")
public class TaskTemplate extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 模板名称 */
  private String templateName;

  /** 模板类型 */
  private String templateType;

  /** 描述 */
  private String description;

  /** 模板内容（JSON字符串） */
  private String contentJson;

  /** 状态（active=启用, inactive=停用） */
  private String status;
}
