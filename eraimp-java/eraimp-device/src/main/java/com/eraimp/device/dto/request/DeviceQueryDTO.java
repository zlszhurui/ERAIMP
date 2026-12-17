package com.eraimp.device.dto.request;

import com.eraimp.common.base.PageParam;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备分页查询DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DeviceQueryDTO extends PageParam {

  private static final long serialVersionUID = 1L;

  /** 设备名称（模糊查询） */
  private String deviceName;

  /** 设备类型 */
  private String deviceType;

  /** 设备状态 */
  private String status;

  /** 协议类型 */
  private String protocolType;
}
