package com.eraimp.device.controller;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.device.entity.OtaPackage;
import com.eraimp.device.entity.OtaTask;
import com.eraimp.device.service.DeviceEnhanceService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * OTA 升级管理
 */
@RestController
@RequestMapping("/api/v1/ota")
@RequiredArgsConstructor
public class OtaController {

  private final DeviceEnhanceService deviceEnhanceService;

  @GetMapping("/packages")
  public R<PageResult<OtaPackage>> pagePackages(@RequestParam Map<String, String> params) {
    return R.ok(deviceEnhanceService.pageOtaPackages(params));
  }

  @GetMapping("/tasks")
  public R<PageResult<OtaTask>> pageTasks(@RequestParam Map<String, String> params) {
    return R.ok(deviceEnhanceService.pageOtaTasks(params));
  }

  @PostMapping("/tasks")
  public R<OtaTask> createTask(@RequestBody Map<String, Object> body) {
    return R.ok(deviceEnhanceService.createOtaTask(body));
  }

  @PutMapping("/tasks/{id}/pause")
  public R<OtaTask> pauseTask(@PathVariable Long id) {
    return R.ok(deviceEnhanceService.pauseOtaTask(id));
  }

  @PutMapping("/tasks/{id}/rollback")
  public R<OtaTask> rollbackTask(@PathVariable Long id) {
    return R.ok(deviceEnhanceService.rollbackOtaTask(id));
  }
}
