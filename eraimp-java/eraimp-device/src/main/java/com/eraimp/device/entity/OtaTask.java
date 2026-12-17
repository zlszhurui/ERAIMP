package com.eraimp.device.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/** OTA 升级任务（biz_ota_task） */
@Data
@TableName("biz_ota_task")
public class OtaTask {

  @TableId(type = IdType.AUTO)
  private Long taskId;

  private Long pkgId;
  private String pkgName;
  private String deviceCode;
  private String deviceName;
  /** gray/all */
  private String strategy;
  private Integer progress;
  /** success/running/paused/failed */
  private String status;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private LocalDateTime startTime;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private LocalDateTime endTime;
}
