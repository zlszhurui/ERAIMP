package com.eraimp.notification.controller;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.notification.service.NotifyFlowService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 告警抑制规则
 */
@RestController
@RequestMapping("/api/v1/alarm/suppress-rules")
@RequiredArgsConstructor
public class SuppressRuleController {

  private final NotifyFlowService notifyFlowService;

  @GetMapping
  public R<PageResult<Map<String, Object>>> pageSuppressRules(@RequestParam Map<String, String> params) {
    return R.ok(notifyFlowService.pageSuppressRules(params));
  }
}
