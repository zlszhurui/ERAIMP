package com.eraimp.device.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备实体类
 * 对应数据库 device 表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("device")
public class Device extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 设备编码 */
  private String deviceCode;

  /** 设备名称 */
  private String deviceName;

  /** 设备类型 */
  private String deviceType;

  /** 子类型 */
  private String subType;

  /** 设备子型号 (CM-M1-A灵动版/CM-M2-S智动版) */
  private String deviceSubtype;

  /** 品牌 */
  private String brand;

  /** 型号 */
  private String model;

  /** 序列号 */
  private String serialNumber;

  /** 区域ID */
  private Long areaId;

  /** IP地址 */
  private String ipAddress;

  /** 端口 */
  private Integer port;

  /** 协议类型 */
  private String protocolType;

  /** ROS2 Domain ID */
  private Integer rosDomainId;

  /** ROS2 节点名称 */
  private String rosNodeName;

  /** MQTT 客户端ID */
  private String mqttClientId;

  /** 固件版本 */
  private String firmwareVersion;

  /** 最后心跳时间 */
  private LocalDateTime lastHeartbeatAt;

  /** 认证配置（JSON字符串，MySQL 5.7兼容） */
  private String authConfig;

  /** 设备状态（online=在线，offline=离线，fault=故障） */
  private String status;

  /** 故障码 */
  private String faultCode;

  /** 电池电量百分比 */
  private BigDecimal batteryLevel;

  /** 任务状态 */
  private String taskStatus;

  /** 产品ID */
  private Long productId;

  /** 安装时间 */
  private LocalDateTime installTime;

  /** 责任人 */
  private String responsiblePerson;

  /** 以下字段在 device 表中不存在，覆盖父类字段 */
  @TableField(exist = false)
  private String createdBy;

  @TableField(exist = false)
  private String updatedBy;

  @TableField(exist = false)
  private Integer isDeleted;
}
