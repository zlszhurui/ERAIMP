package com.eraimp.device.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/**
 * 设备台账-资产（biz_asset）
 * 字段与前端台账页/assetMock 严格同源
 */
@Data
@TableName("biz_asset")
public class Asset {

  @TableId(type = IdType.AUTO)
  private Long id;

  /** 资产编号（与设备编码同源，接入后即 device.device_code） */
  private String assetNo;
  private String deviceName;
  /** robot-dog/robot-wheel/camera/ai-glasses/drone */
  private String deviceType;
  private String brandModel;
  private String sn;
  private String firmwareVersion;
  private LocalDate arrivalDate;
  private String scene;
  /** inventory/enrolling/verifying/trial/active/retired */
  private String status;
  private String remark;

  private LocalDateTime createdAt;
  private Integer isDeleted;
}
