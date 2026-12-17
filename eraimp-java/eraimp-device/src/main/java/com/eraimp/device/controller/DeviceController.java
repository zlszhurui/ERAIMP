package com.eraimp.device.controller;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.device.dto.request.DeviceAddDTO;
import com.eraimp.device.dto.request.DeviceQueryDTO;
import com.eraimp.device.dto.response.DeviceDTO;
import com.eraimp.device.entity.Device;
import com.eraimp.device.service.DeviceService;

import javax.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 设备管理控制器
 */
@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
@Validated
public class DeviceController {

  private final DeviceService deviceService;

  /**
   * 分页查询设备列表
   *
   * @param queryDTO 查询参数
   * @return 分页结果
   */
  @GetMapping
  public R<PageResult<DeviceDTO>> pageDevices(DeviceQueryDTO queryDTO) {
    PageResult<DeviceDTO> result = deviceService.pageDevices(queryDTO);
    return R.ok(result);
  }

  /**
   * 查询设备详情
   *
   * @param id 设备ID
   * @return 设备详情
   */
  @GetMapping("/{id}")
  public R<DeviceDTO> getDeviceById(@PathVariable Long id) {
    DeviceDTO dto = deviceService.getDeviceById(id);
    return R.ok(dto);
  }

  /**
   * 新增设备
   *
   * @param addDTO 设备新增DTO
   * @return 新增后的设备信息
   */
  @PostMapping
  public R<DeviceDTO> addDevice(@Valid @RequestBody DeviceAddDTO addDTO) {
    DeviceDTO dto = deviceService.addDevice(addDTO);
    return R.ok(dto);
  }

  /**
   * 更新设备
   *
   * @param id     设备ID
   * @param device 设备信息
   * @return 更新后的设备信息
   */
  @PutMapping("/{id}")
  public R<DeviceDTO> updateDevice(@PathVariable Long id, @RequestBody Device device) {
    device.setId(id);
    DeviceDTO dto = deviceService.updateDevice(device);
    return R.ok(dto);
  }

  /**
   * 删除设备（逻辑删除）
   *
   * @param id 设备ID
   * @return 操作结果
   */
  @DeleteMapping("/{id}")
  public R<Void> deleteDevice(@PathVariable Long id) {
    deviceService.deleteDevice(id);
    return R.ok();
  }
}
