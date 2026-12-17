package com.eraimp.device.controller;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.device.entity.Fence;
import com.eraimp.device.service.DeviceEnhanceService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 电子围栏
 */
@RestController
@RequestMapping("/api/v1/fences")
@RequiredArgsConstructor
public class FenceController {

  private final DeviceEnhanceService deviceEnhanceService;

  @GetMapping
  public R<PageResult<Fence>> pageFences(@RequestParam Map<String, String> params) {
    return R.ok(deviceEnhanceService.pageFences(params));
  }

  @PostMapping
  public R<Fence> createFence(@RequestBody Fence fence) {
    return R.ok(deviceEnhanceService.createFence(fence));
  }

  @PutMapping("/{id}")
  public R<Fence> updateFence(@PathVariable Long id, @RequestBody Fence fence) {
    return R.ok(deviceEnhanceService.updateFence(id, fence));
  }

  @DeleteMapping("/{id}")
  public R<Void> deleteFence(@PathVariable Long id) {
    deviceEnhanceService.deleteFence(id);
    return R.ok();
  }
}
