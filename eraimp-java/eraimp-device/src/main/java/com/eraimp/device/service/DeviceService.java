package com.eraimp.device.service;

import com.eraimp.common.result.PageResult;
import com.eraimp.device.dto.request.DeviceAddDTO;
import com.eraimp.device.dto.request.DeviceQueryDTO;
import com.eraimp.device.dto.response.DeviceDTO;
import com.eraimp.device.entity.Device;

/**
 * 设备服务接口
 */
public interface DeviceService {

  /**
   * 分页查询设备列表
   *
   * @param queryDTO 查询参数
   * @return 分页结果
   */
  PageResult<DeviceDTO> pageDevices(DeviceQueryDTO queryDTO);

  /**
   * 根据ID查询设备详情
   *
   * @param id 设备ID
   * @return 设备DTO
   */
  DeviceDTO getDeviceById(Long id);

  /**
   * 新增设备
   *
   * @param addDTO 设备新增DTO
   * @return 设备DTO
   */
  DeviceDTO addDevice(DeviceAddDTO addDTO);

  /**
   * 更新设备
   *
   * @param device 设备实体
   * @return 设备DTO
   */
  DeviceDTO updateDevice(Device device);

  /**
   * 删除设备（逻辑删除）
   *
   * @param id 设备ID
   */
  void deleteDevice(Long id);
}
