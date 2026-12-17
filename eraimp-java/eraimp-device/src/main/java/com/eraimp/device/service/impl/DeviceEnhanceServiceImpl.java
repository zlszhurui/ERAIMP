package com.eraimp.device.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eraimp.common.result.PageResult;
import com.eraimp.device.entity.Device;
import com.eraimp.device.entity.DeviceShadow;
import com.eraimp.device.entity.Fence;
import com.eraimp.device.entity.IotDevice;
import com.eraimp.device.entity.IotPolicy;
import com.eraimp.device.entity.MaintOrder;
import com.eraimp.device.entity.MaintPart;
import com.eraimp.device.entity.OtaPackage;
import com.eraimp.device.entity.OtaTask;
import com.eraimp.device.mapper.DeviceMapper;
import com.eraimp.device.mapper.DeviceShadowMapper;
import com.eraimp.device.mapper.FenceMapper;
import com.eraimp.device.mapper.IotDeviceMapper;
import com.eraimp.device.mapper.IotPolicyMapper;
import com.eraimp.device.mapper.MaintOrderMapper;
import com.eraimp.device.mapper.MaintPartMapper;
import com.eraimp.device.mapper.OtaPackageMapper;
import com.eraimp.device.mapper.OtaTaskMapper;
import com.eraimp.device.service.DeviceEnhanceService;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * 设备运维扩展服务实现：OTA / 设备影子 / 维保 / 电子围栏 / 设施联动
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceEnhanceServiceImpl implements DeviceEnhanceService {

  private final OtaPackageMapper otaPackageMapper;

  private final OtaTaskMapper otaTaskMapper;

  private final DeviceShadowMapper deviceShadowMapper;

  private final MaintOrderMapper maintOrderMapper;

  private final MaintPartMapper maintPartMapper;

  private final FenceMapper fenceMapper;

  private final IotDeviceMapper iotDeviceMapper;

  private final IotPolicyMapper iotPolicyMapper;

  private final DeviceMapper deviceMapper;

  private final ObjectMapper objectMapper = new ObjectMapper();

  private static int intParam(Map<String, String> params, String key, int def) {
    if (params == null || params.get(key) == null || params.get(key).isEmpty()) {
      return def;
    }
    try {
      return Integer.parseInt(params.get(key));
    } catch (NumberFormatException e) {
      return def;
    }
  }

  private static String strParam(Map<String, String> params, String key) {
    if (params == null) {
      return null;
    }
    String v = params.get(key);
    return StringUtils.hasText(v) ? v : null;
  }

  // ===== OTA =====

  @Override
  public PageResult<OtaPackage> pageOtaPackages(Map<String, String> params) {
    Page<OtaPackage> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 10));
    LambdaQueryWrapper<OtaPackage> wrapper = new LambdaQueryWrapper<>();
    String keyword = strParam(params, "keyword");
    if (keyword != null) {
      wrapper.and(w -> w.like(OtaPackage::getPkgName, keyword)
          .or().like(OtaPackage::getDeviceModel, keyword)
          .or().like(OtaPackage::getVersion, keyword));
    }
    String status = strParam(params, "status");
    if (status != null) {
      wrapper.eq(OtaPackage::getStatus, status);
    }
    String pkgType = strParam(params, "pkgType");
    if (pkgType != null) {
      wrapper.eq(OtaPackage::getPkgType, pkgType);
    }
    wrapper.orderByDesc(OtaPackage::getReleaseTime);
    return PageResult.of(otaPackageMapper.selectPage(page, wrapper));
  }

  @Override
  public PageResult<OtaTask> pageOtaTasks(Map<String, String> params) {
    Page<OtaTask> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 10));
    LambdaQueryWrapper<OtaTask> wrapper = new LambdaQueryWrapper<>();
    String deviceCode = strParam(params, "deviceCode");
    if (deviceCode != null) {
      wrapper.eq(OtaTask::getDeviceCode, deviceCode);
    }
    String status = strParam(params, "status");
    if (status != null) {
      wrapper.eq(OtaTask::getStatus, status);
    }
    wrapper.orderByDesc(OtaTask::getTaskId);
    return PageResult.of(otaTaskMapper.selectPage(page, wrapper));
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public OtaTask createOtaTask(Map<String, Object> body) {
    Long pkgId = body.get("pkgId") == null ? null : Long.valueOf(body.get("pkgId").toString());
    Object codesObj = body.get("deviceCodes");
    List<String> deviceCodes;
    if (codesObj instanceof List) {
      deviceCodes = new java.util.ArrayList<>();
      for (Object o : (List<?>) codesObj) {
        deviceCodes.add(String.valueOf(o));
      }
    } else if (codesObj == null) {
      deviceCodes = java.util.Collections.emptyList();
    } else {
      deviceCodes = java.util.Collections.singletonList(String.valueOf(codesObj));
    }
    if (pkgId == null || CollectionUtils.isEmpty(deviceCodes)) {
      throw new IllegalArgumentException("pkgId 与 deviceCodes 不能为空");
    }
    String strategy = body.get("strategy") == null ? "gray" : String.valueOf(body.get("strategy"));

    OtaPackage pkg = otaPackageMapper.selectById(pkgId);
    String pkgName = pkg == null ? ("PKG-" + pkgId) : pkg.getPkgName();

    OtaTask first = null;
    for (String deviceCode : deviceCodes) {
      OtaTask task = new OtaTask();
      task.setPkgId(pkgId);
      task.setPkgName(pkgName);
      task.setDeviceCode(deviceCode);
      task.setDeviceName(resolveDeviceName(deviceCode));
      task.setStrategy(strategy);
      task.setProgress(0);
      task.setStatus("running");
      task.setStartTime(LocalDateTime.now());
      otaTaskMapper.insert(task);
      if (first == null) {
        first = task;
      }
    }
    return first;
  }

  @Override
  public OtaTask pauseOtaTask(Long id) {
    OtaTask task = otaTaskMapper.selectById(id);
    if (task != null) {
      task.setStatus("paused");
      otaTaskMapper.updateById(task);
    }
    return task;
  }

  @Override
  public OtaTask rollbackOtaTask(Long id) {
    OtaTask task = otaTaskMapper.selectById(id);
    if (task != null) {
      task.setStatus("failed");
      task.setEndTime(LocalDateTime.now());
      otaTaskMapper.updateById(task);
    }
    return task;
  }

  // ===== 设备影子 =====

  @Override
  public PageResult<DeviceShadow> pageShadows(Map<String, String> params) {
    Page<DeviceShadow> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 10));
    LambdaQueryWrapper<DeviceShadow> wrapper = new LambdaQueryWrapper<>();
    String deviceCode = strParam(params, "deviceCode");
    if (deviceCode != null) {
      wrapper.eq(DeviceShadow::getDeviceCode, deviceCode);
    }
    String syncState = strParam(params, "syncState");
    if (syncState != null) {
      wrapper.eq(DeviceShadow::getSyncState, syncState);
    }
    wrapper.orderByAsc(DeviceShadow::getId);
    return PageResult.of(deviceShadowMapper.selectPage(page, wrapper));
  }

  @Override
  public DeviceShadow getShadow(Long id) {
    return deviceShadowMapper.selectById(id);
  }

  @Override
  public DeviceShadow pushShadowDesired(Long id, Map<String, Object> body) {
    DeviceShadow shadow = deviceShadowMapper.selectById(id);
    if (shadow == null) {
      throw new IllegalArgumentException("影子不存在: " + id);
    }
    try {
      shadow.setDesired(objectMapper.writeValueAsString(body));
    } catch (Exception e) {
      log.warn("影子 desired 序列化失败: {}", e.getMessage());
    }
    shadow.setSyncState("pending");
    shadow.setLastSyncTime(LocalDateTime.now());
    deviceShadowMapper.updateById(shadow);
    return shadow;
  }

  // ===== 维保 =====

  @Override
  public PageResult<MaintOrder> pageMaintOrders(Map<String, String> params) {
    Page<MaintOrder> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 10));
    LambdaQueryWrapper<MaintOrder> wrapper = new LambdaQueryWrapper<>();
    String deviceCode = strParam(params, "deviceCode");
    if (deviceCode != null) {
      wrapper.eq(MaintOrder::getDeviceCode, deviceCode);
    }
    String status = strParam(params, "status");
    if (status != null) {
      wrapper.eq(MaintOrder::getStatus, status);
    }
    wrapper.orderByDesc(MaintOrder::getOrderId);
    return PageResult.of(maintOrderMapper.selectPage(page, wrapper));
  }

  @Override
  public PageResult<MaintPart> pageMaintParts(Map<String, String> params) {
    Page<MaintPart> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 10));
    LambdaQueryWrapper<MaintPart> wrapper = new LambdaQueryWrapper<>();
    String keyword = strParam(params, "keyword");
    if (keyword != null) {
      wrapper.and(w -> w.like(MaintPart::getPartCode, keyword).or().like(MaintPart::getPartName, keyword));
    }
    wrapper.orderByAsc(MaintPart::getPartId);
    return PageResult.of(maintPartMapper.selectPage(page, wrapper));
  }

  // ===== 电子围栏 =====

  @Override
  public PageResult<Fence> pageFences(Map<String, String> params) {
    Page<Fence> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 50));
    LambdaQueryWrapper<Fence> wrapper = new LambdaQueryWrapper<>();
    String fenceName = strParam(params, "fenceName");
    if (fenceName != null) {
      wrapper.like(Fence::getFenceName, fenceName);
    }
    String enabled = strParam(params, "enabled");
    if (enabled != null) {
      wrapper.eq(Fence::getEnabled, Integer.valueOf(enabled));
    }
    wrapper.orderByAsc(Fence::getFenceId);
    return PageResult.of(fenceMapper.selectPage(page, wrapper));
  }

  @Override
  public Fence createFence(Fence fence) {
    if (fence.getEnabled() == null) {
      fence.setEnabled(1);
    }
    if (fence.getTodayEvents() == null) {
      fence.setTodayEvents(0);
    }
    fenceMapper.insert(fence);
    return fence;
  }

  @Override
  public Fence updateFence(Long id, Fence fence) {
    Fence exists = fenceMapper.selectById(id);
    if (exists == null) {
      throw new IllegalArgumentException("围栏不存在: " + id);
    }
    fence.setFenceId(id);
    fenceMapper.updateById(fence);
    return fenceMapper.selectById(id);
  }

  @Override
  public void deleteFence(Long id) {
    fenceMapper.deleteById(id);
  }

  // ===== 设施联动 =====

  @Override
  public PageResult<IotDevice> pageIotDevices(Map<String, String> params) {
    Page<IotDevice> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 50));
    LambdaQueryWrapper<IotDevice> wrapper = new LambdaQueryWrapper<>();
    String iotType = strParam(params, "iotType");
    if (iotType != null) {
      wrapper.eq(IotDevice::getIotType, iotType);
    }
    wrapper.orderByAsc(IotDevice::getIotId);
    return PageResult.of(iotDeviceMapper.selectPage(page, wrapper));
  }

  @Override
  public PageResult<IotPolicy> pageIotPolicies(Map<String, String> params) {
    Page<IotPolicy> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 50));
    LambdaQueryWrapper<IotPolicy> wrapper = new LambdaQueryWrapper<>();
    String enabled = strParam(params, "enabled");
    if (enabled != null) {
      wrapper.eq(IotPolicy::getEnabled, Integer.valueOf(enabled));
    }
    wrapper.orderByAsc(IotPolicy::getPolicyId);
    return PageResult.of(iotPolicyMapper.selectPage(page, wrapper));
  }

  /** 根据设备编码查设备名称（找不到时回退编码） */
  private String resolveDeviceName(String deviceCode) {
    Device device = deviceMapper.selectOne(
        new LambdaQueryWrapper<Device>().eq(Device::getDeviceCode, deviceCode).last("LIMIT 1"));
    return device == null ? deviceCode : device.getDeviceName();
  }
}
