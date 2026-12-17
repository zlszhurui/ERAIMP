package com.eraimp.notification.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 通知配置实体
 * 对应数据库 notification_config 表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("notification_config")
public class NotificationConfig extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 配置名称 */
  private String configName;

  /** 通知类型（email=邮件, sms=短信, webhook=Web钩子, in_app=站内消息） */
  private String notificationType;

  /** 接收者（邮箱地址、手机号、URL或用户ID） */
  private String recipient;

  /** 是否启用（0=否, 1=是） */
  private Integer enabled;

  /** 描述 */
  private String description;
}
