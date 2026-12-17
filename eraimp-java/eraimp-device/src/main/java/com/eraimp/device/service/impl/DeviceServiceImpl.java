package com.eraimp.device.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.eraimp.common.exception.BusinessException;
import com.eraimp.common.result.PageResult;
import com.eraimp.device.convert.DeviceConvert;
import com.eraimp.device.dto.request.DeviceAddDTO;
import com.eraimp.device.dto.request.DeviceQueryDTO;
import com.eraimp.device.dto.response.DeviceDTO;
import com.eraimp.device.entity.Asset;
import com.eraimp.device.entity.Device;
import com.eraimp.device.mapper.AssetMapper;
import com.eraimp.device.mapper.DeviceMapper;
import com.eraimp.device.service.DeviceService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 设备服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceServiceImpl implements DeviceService {

  private final DeviceMapper deviceMapper;
  private final DeviceConvert deviceConvert;
  private final AssetMapper assetMapper;

  @Override
  public PageResult<DeviceDTO> pageDevices(DeviceQueryDTO queryDTO) {
    // 构建分页对象
    Page<Device> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

    // 构建查询条件
    LambdaQueryWrapper<Device> wrapper = new LambdaQueryWrapper<>();
    wrapper.like(StringUtils.hasText(queryDTO.getDeviceName()),
            Device::getDeviceName, queryDTO.getDeviceName())
        .eq(StringUtils.hasText(queryDTO.getDeviceType()),
            Device::getDeviceType, queryDTO.getDeviceType())
        .eq(StringUtils.hasText(queryDTO.getStatus()),
            Device::getStatus, queryDTO.getStatus())
        .eq(StringUtils.hasText(queryDTO.getProtocolType()),
            Device::getProtocolType, queryDTO.getProtocolType())
        .orderByDesc(Device::getCreatedAt);

    // 执行分页查询
    IPage<Device> devicePage = deviceMapper.selectPage(page, wrapper);

    // 转换结果
    List<DeviceDTO> dtoList = devicePage.getRecords().stream()
        .map(deviceConvert::toDTO)
        .collect(Collectors.toList());

    return new PageResult<>(dtoList, devicePage.getTotal());
  }

  @Override
  public DeviceDTO getDeviceById(Long id) {
    Device device = deviceMapper.selectById(id);
    if (device == null) {
      throw new BusinessException(404, "设备不存在: " + id);
    }
    return deviceConvert.toDTO(device);
  }

  @Override
  public DeviceDTO addDevice(DeviceAddDTO addDTO) {
    // 检查设备编码是否重复
    LambdaQueryWrapper<Device> checkWrapper = new LambdaQueryWrapper<>();
    checkWrapper.eq(Device::getDeviceCode, addDTO.getDeviceCode());
    Long count = deviceMapper.selectCount(checkWrapper);
    if (count > 0) {
      throw new BusinessException(400, "设备编码已存在: " + addDTO.getDeviceCode());
    }

    // DTO转实体
    Device device = deviceConvert.toEntity(addDTO);

    // 设置默认状态
    if (device.getStatus() == null) {
      device.setStatus("offline");
    }

    // 插入数据库
    deviceMapper.insert(device);
    log.info("新增设备成功: deviceCode={}", device.getDeviceCode());

    // 闭环联动：接入落库后，台账对应资产（asset_no = device_code）状态流转为「待验证」
    Asset asset = assetMapper.selectOne(new LambdaQueryWrapper<Asset>()
        .eq(Asset::getAssetNo, device.getDeviceCode()).last("LIMIT 1"));
    if (asset != null) {
      asset.setStatus("verifying");
      assetMapper.updateById(asset);
      log.info("台账状态联动更新: assetNo={} -> verifying", asset.getAssetNo());
    }

    return deviceConvert.toDTO(device);
  }

  @Override
  public DeviceDTO updateDevice(Device device) {
    // 检查设备是否存在
    Device existing = deviceMapper.selectById(device.getId());
    if (existing == null) {
      throw new BusinessException(404, "设备不存在: " + device.getId());
    }

    // 更新数据库
    deviceMapper.updateById(device);
    log.info("更新设备成功: id={}", device.getId());

    // 返回更新后的数据
    Device updated = deviceMapper.selectById(device.getId());
    return deviceConvert.toDTO(updated);
  }

  @Override
  public void deleteDevice(Long id) {
    // 检查设备是否存在
    Device existing = deviceMapper.selectById(id);
    if (existing == null) {
      throw new BusinessException(404, "设备不存在: " + id);
    }

    // 逻辑删除
    deviceMapper.deleteById(id);
    log.info("删除设备成功: id={}", id);
  }
}
