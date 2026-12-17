package com.eraimp.device.dto.response;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * 设备响应DTO
 */
@Data
public class DeviceDTO implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 主键ID */
  private Long id;

  /** 设备编码 */
  private String deviceCode;

  /** 设备名称 */
  private String deviceName;

  /** 设备类型 */
  private String deviceType;

  /** 子类型 */
  private String subType;

  /** 设备子型号 */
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

  /** 认证配置 */
  private String authConfig;

  /** 设备状态 */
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

  /** 创建时间 */
  private LocalDateTime createdAt;

  /** 更新时间 */
  private LocalDateTime updatedAt;
}
