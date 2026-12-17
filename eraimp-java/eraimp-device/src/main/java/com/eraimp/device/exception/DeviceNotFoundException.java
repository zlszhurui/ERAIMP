package com.eraimp.device.exception;

import com.eraimp.common.exception.BusinessException;

/**
 * 设备未找到异常
 */
public class DeviceNotFoundException extends BusinessException {

  private static final long serialVersionUID = 1L;

  /**
   * 构造设备未找到异常
   *
   * @param id 设备ID
   */
  public DeviceNotFoundException(Long id) {
    super(404, "设备不存在: " + id);
  }
}
