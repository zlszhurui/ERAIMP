package com.eraimp.device.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/** 插件事件日志（biz_plugin_event_log）：插件沿流主动上报的事件 */
@Data
@TableName("biz_plugin_event_log")
public class PluginEventLog {

  @TableId(type = IdType.AUTO)
  private Long id;

  /** 事件类型，如 robot.status.update */
  private String eventType;
  /** 事件来源（序列号） */
  private String source;
  /** 事件数据 JSON */
  private String dataJson;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private LocalDateTime createTime;
}
