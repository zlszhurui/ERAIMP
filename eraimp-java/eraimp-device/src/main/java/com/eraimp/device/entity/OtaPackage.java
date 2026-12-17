package com.eraimp.device.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/** OTA 资源包（biz_ota_package） */
@Data
@TableName("biz_ota_package")
public class OtaPackage {

  private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  @TableId(type = IdType.AUTO)
  private Long pkgId;

  private String pkgName;
  /** firmware/adapter/apk/resource */
  private String pkgType;
  private String deviceModel;
  private String version;
  private Integer sizeMb;
  /** released/testing/deprecated */
  private String status;
  private String releaseNote;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private LocalDateTime releaseTime;
}
