package com.eraimp.device.service;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.device.entity.DeviceShadow;
import com.eraimp.device.entity.Fence;
import com.eraimp.device.entity.IotDevice;
import com.eraimp.device.entity.IotPolicy;
import com.eraimp.device.entity.MaintOrder;
import com.eraimp.device.entity.MaintPart;
import com.eraimp.device.entity.OtaPackage;
import com.eraimp.device.entity.OtaTask;

/**
 * 设备运维扩展服务：OTA / 设备影子 / 维保 / 电子围栏 / 设施联动
 */
public interface DeviceEnhanceService {

  // ===== OTA =====
  PageResult<OtaPackage> pageOtaPackages(Map<String, String> params);

  PageResult<OtaTask> pageOtaTasks(Map<String, String> params);

  OtaTask createOtaTask(Map<String, Object> body);

  OtaTask pauseOtaTask(Long id);

  OtaTask rollbackOtaTask(Long id);

  // ===== 设备影子 =====
  PageResult<DeviceShadow> pageShadows(Map<String, String> params);

  DeviceShadow getShadow(Long id);

  DeviceShadow pushShadowDesired(Long id, Map<String, Object> body);

  // ===== 维保 =====
  PageResult<MaintOrder> pageMaintOrders(Map<String, String> params);

  PageResult<MaintPart> pageMaintParts(Map<String, String> params);

  // ===== 电子围栏 =====
  PageResult<Fence> pageFences(Map<String, String> params);

  Fence createFence(Fence fence);

  Fence updateFence(Long id, Fence fence);

  void deleteFence(Long id);

  // ===== 设施联动 =====
  PageResult<IotDevice> pageIotDevices(Map<String, String> params);

  PageResult<IotPolicy> pageIotPolicies(Map<String, String> params);
}
