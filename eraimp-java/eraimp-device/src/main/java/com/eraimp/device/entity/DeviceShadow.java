package com.eraimp.device.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/** 设备影子（biz_device_shadow） */
@Data
@TableName("biz_device_shadow")
public class DeviceShadow {

  @TableId(type = IdType.AUTO)
  private Long id;

  private String deviceId;
  private String deviceCode;
  private String deviceName;
  private Integer online;
  /** synced/pending/none */
  private String syncState;
  /** 上报态JSON */
  private String reported;
  /** 期望态JSON */
  private String desired;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private LocalDateTime lastSyncTime;
}
