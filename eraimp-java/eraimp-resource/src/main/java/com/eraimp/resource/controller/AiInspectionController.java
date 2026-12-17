package com.eraimp.resource.controller;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.resource.entity.AiInspection;
import com.eraimp.resource.service.OpsDataService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI 巡检（判读记录 + 模型配置）
 */
@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AiInspectionController {

  private final OpsDataService opsDataService;

  @GetMapping("/inspections")
  public R<PageResult<AiInspection>> pageInspections(@RequestParam Map<String, String> params) {
    return R.ok(opsDataService.pageAiInspections(params));
  }

  @GetMapping("/models")
  public R<PageResult<Map<String, Object>>> pageModels(@RequestParam Map<String, String> params) {
    return R.ok(opsDataService.pageAiModels(params));
  }
}
