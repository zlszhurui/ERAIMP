package com.eraimp.resource.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/** 开放平台 Webhook 订阅（biz_webhook） */
@Data
@TableName("biz_webhook")
public class Webhook {

  @TableId(type = IdType.AUTO)
  private Long hookId;

  private String name;
  private String url;
  /** 订阅事件JSON数组 */
  private String events;
  private String secret;
  /** active/paused */
  private String status;
  private Integer todayPushed;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private LocalDateTime lastPushTime;

  private Integer lastCode;
}
