package com.eraimp.notification.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/** 告警通知渠道（biz_notify_channel） */
@Data
@TableName("biz_notify_channel")
public class NotifyChannel {

  @TableId(type = IdType.AUTO)
  private Long channelId;

  private String channelName;
  /** sms/email/wecom/dingtalk/phone/feishu */
  private String channelType;
  private String receivers;
  private Integer enabled;
  private Integer todaySent;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private LocalDateTime lastSendTime;
}
