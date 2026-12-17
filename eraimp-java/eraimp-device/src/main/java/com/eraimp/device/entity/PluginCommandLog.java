package com.eraimp.device.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/** 插件命令下发日志（biz_plugin_command_log） */
@Data
@TableName("biz_plugin_command_log")
public class PluginCommandLog {

  @TableId(type = IdType.AUTO)
  private Long id;

  /** 请求ID（平台生成，响应原样回传） */
  private String requestId;
  /** 目标机器人序列号 */
  private String serialNumber;
  /** 能力ID，如 robot.control */
  private String capabilityId;
  /** 命令名，如 stand */
  private String command;
  /** 下发参数 JSON */
  private String paramsJson;
  /** 是否成功 */
  private Integer success;
  /** 响应结果 JSON */
  private String resultJson;
  /** 错误信息 */
  private String errorMessage;
  /** 执行耗时（毫秒） */
  private Long durationMs;

  /** 设备名称（关联 biz_plugin_robot，查询时回填） */
  @TableField(exist = false)
  private String robotName;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private LocalDateTime createTime;
}
