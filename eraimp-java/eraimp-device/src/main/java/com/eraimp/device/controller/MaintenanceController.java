package com.eraimp.device.controller;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.device.entity.MaintOrder;
import com.eraimp.device.entity.MaintPart;
import com.eraimp.device.service.DeviceEnhanceService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 维保管理（工单 + 备件）
 */
@RestController
@RequestMapping("/api/v1/maintenance")
@RequiredArgsConstructor
public class MaintenanceController {

  private final DeviceEnhanceService deviceEnhanceService;

  @GetMapping("/orders")
  public R<PageResult<MaintOrder>> pageOrders(@RequestParam Map<String, String> params) {
    return R.ok(deviceEnhanceService.pageMaintOrders(params));
  }

  @GetMapping("/parts")
  public R<PageResult<MaintPart>> pageParts(@RequestParam Map<String, String> params) {
    return R.ok(deviceEnhanceService.pageMaintParts(params));
  }
}
