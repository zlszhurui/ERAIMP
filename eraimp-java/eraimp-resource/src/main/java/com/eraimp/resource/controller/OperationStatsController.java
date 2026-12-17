package com.eraimp.resource.controller;

import java.util.Map;

import com.eraimp.common.result.R;
import com.eraimp.resource.service.OpsDataService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运营看板聚合统计
 */
@RestController
@RequestMapping("/api/v1/operation")
@RequiredArgsConstructor
public class OperationStatsController {

  private final OpsDataService opsDataService;

  @GetMapping("/stats")
  public R<Map<String, Object>> getStats(@RequestParam(required = false, defaultValue = "14") Integer days) {
    return R.ok(opsDataService.getOperationStats(days == null ? 14 : days));
  }
}
