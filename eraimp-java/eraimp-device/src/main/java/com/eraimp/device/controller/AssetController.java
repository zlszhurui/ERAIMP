package com.eraimp.device.controller;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.device.service.AssetService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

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
 * 设备台账控制器（设备新增的唯一入口）
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/assets")
@RequiredArgsConstructor
public class AssetController {

  private final AssetService assetService;

  /** 分页查询 */
  @GetMapping
  public R<PageResult<Map<String, Object>>> list(@RequestParam Map<String, String> params) {
    return R.ok(assetService.pageAssets(params));
  }

  /** 状态统计 */
  @GetMapping("/stats")
  public R<Map<String, Long>> stats() {
    return R.ok(assetService.getStats());
  }

  /** 登记资产 */
  @PostMapping
  public R<Map<String, Object>> add(@RequestBody Map<String, Object> body) {
    return R.ok(assetService.addAsset(body));
  }

  /** 更新资产 */
  @PutMapping("/{id}")
  public R<Map<String, Object>> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
    return R.ok(assetService.updateAsset(id, body));
  }

  /** 删除资产 */
  @DeleteMapping("/{id}")
  public R<Void> delete(@PathVariable Long id) {
    assetService.deleteAsset(id);
    return R.ok();
  }
}
