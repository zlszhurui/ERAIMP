package com.eraimp.device.dto.request;

import java.io.Serializable;

import javax.validation.constraints.NotBlank;

import lombok.Data;

/**
 * 设备新增DTO
 */
@Data
public class DeviceAddDTO implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 设备编码 */
  @NotBlank(message = "设备编码不能为空")
  private String deviceCode;

  /** 设备名称 */
  @NotBlank(message = "设备名称不能为空")
  private String deviceName;

  /** 设备类型 */
  @NotBlank(message = "设备类型不能为空")
  private String deviceType;

  /** 子类型 */
  private String subType;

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

  /** 责任人 */
  private String responsiblePerson;
}
