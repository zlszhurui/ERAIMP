package com.eraimp.device.convert;

import org.mapstruct.Mapper;

import com.eraimp.device.dto.request.DeviceAddDTO;
import com.eraimp.device.dto.response.DeviceDTO;
import com.eraimp.device.entity.Device;

/**
 * 设备对象转换器
 */
@Mapper(componentModel = "spring")
public interface DeviceConvert {

  /**
   * 实体转DTO
   *
   * @param device 设备实体
   * @return 设备DTO
   */
  DeviceDTO toDTO(Device device);

  /**
   * 新增DTO转实体
   *
   * @param dto 设备新增DTO
   * @return 设备实体
   */
  Device toEntity(DeviceAddDTO dto);
}
