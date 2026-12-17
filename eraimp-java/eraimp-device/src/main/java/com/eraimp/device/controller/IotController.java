package com.eraimp.device.controller;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.device.entity.IotDevice;
import com.eraimp.device.entity.IotPolicy;
import com.eraimp.device.service.DeviceEnhanceService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 设施联动（IoT 设备 + 联动策略）
 */
@RestController
@RequestMapping("/api/v1/iot")
@RequiredArgsConstructor
public class IotController {

  private final DeviceEnhanceService deviceEnhanceService;

  @GetMapping("/devices")
  public R<PageResult<IotDevice>> pageDevices(@RequestParam Map<String, String> params) {
    return R.ok(deviceEnhanceService.pageIotDevices(params));
  }

  @GetMapping("/policies")
  public R<PageResult<IotPolicy>> pagePolicies(@RequestParam Map<String, String> params) {
    return R.ok(deviceEnhanceService.pageIotPolicies(params));
  }
}
