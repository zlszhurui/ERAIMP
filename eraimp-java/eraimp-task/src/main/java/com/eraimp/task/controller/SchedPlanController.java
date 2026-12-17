package com.eraimp.task.controller;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.task.entity.SchedPlan;
import com.eraimp.task.service.TaskFlowService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 定时计划
 */
@RestController
@RequestMapping("/api/v1/schedule/plans")
@RequiredArgsConstructor
public class SchedPlanController {

  private final TaskFlowService taskFlowService;

  @GetMapping
  public R<PageResult<SchedPlan>> pagePlans(@RequestParam Map<String, String> params) {
    return R.ok(taskFlowService.pageSchedPlans(params));
  }

  @PostMapping("/{id}/run")
  public R<SchedPlan> runPlan(@PathVariable Long id) {
    return R.ok(taskFlowService.runSchedPlan(id));
  }
}
