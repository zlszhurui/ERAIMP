package com.eraimp.task.controller;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.task.entity.ChargePolicy;
import com.eraimp.task.service.TaskFlowService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 回充策略
 */
@RestController
@RequestMapping("/api/v1/charge/policies")
@RequiredArgsConstructor
public class ChargePolicyController {

  private final TaskFlowService taskFlowService;

  @GetMapping
  public R<PageResult<ChargePolicy>> pagePolicies(@RequestParam Map<String, String> params) {
    return R.ok(taskFlowService.pageChargePolicies(params));
  }
}
