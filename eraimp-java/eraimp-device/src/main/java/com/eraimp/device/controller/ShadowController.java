package com.eraimp.device.controller;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.device.entity.DeviceShadow;
import com.eraimp.device.service.DeviceEnhanceService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 设备影子（远程配置下发）
 */
@RestController
@RequestMapping("/api/v1/shadows")
@RequiredArgsConstructor
public class ShadowController {

  private final DeviceEnhanceService deviceEnhanceService;

  @GetMapping
  public R<PageResult<DeviceShadow>> pageShadows(@RequestParam Map<String, String> params) {
    return R.ok(deviceEnhanceService.pageShadows(params));
  }

  @GetMapping("/{id}")
  public R<DeviceShadow> getShadow(@PathVariable Long id) {
    return R.ok(deviceEnhanceService.getShadow(id));
  }

  @PutMapping("/{id}/desired")
  public R<DeviceShadow> pushDesired(@PathVariable Long id, @RequestBody Map<String, Object> body) {
    return R.ok(deviceEnhanceService.pushShadowDesired(id, body));
  }
}
