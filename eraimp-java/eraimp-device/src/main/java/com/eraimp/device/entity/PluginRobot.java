package com.eraimp.device.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/** 机器人插件档案（biz_plugin_robot）：插件注册消息落库，重复注册按序列号更新 */
@Data
@TableName("biz_plugin_robot")
public class PluginRobot {

  @TableId(type = IdType.AUTO)
  private Long id;

  /** 设备序列号（全局唯一，插件身份标识） */
  private String serialNumber;
  /** 插件名，如 deep-robot-plugin */
  private String pluginName;
  /** 厂商代码 */
  private String vendor;
  /** 插件版本 */
  private String version;
  /** robot / robotdog */
  private String deviceType;
  /** 机型名，如 CMCC-Go2 */
  private String model;
  /** 机器人编码（现场编号） */
  private String robotId;
  /** 显示名称，如 "巡检1号" */
  private String robotName;
  /** 摄像头流列表 JSON */
  private String cameraStreams;
  /** 是否在线（注册=1，断流/心跳超时=0） */
  private Integer online;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private LocalDateTime registerTime;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private LocalDateTime lastHeartbeatTime;
}
