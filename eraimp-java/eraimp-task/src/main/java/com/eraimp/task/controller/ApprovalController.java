package com.eraimp.task.controller;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.task.entity.Approval;
import com.eraimp.task.service.TaskFlowService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 任务审批
 */
@RestController
@RequestMapping("/api/v1/approvals")
@RequiredArgsConstructor
public class ApprovalController {

  private final TaskFlowService taskFlowService;

  @GetMapping
  public R<PageResult<Approval>> pageApprovals(@RequestParam Map<String, String> params) {
    return R.ok(taskFlowService.pageApprovals(params));
  }

  @PutMapping("/{id}/decide")
  public R<Approval> decide(@PathVariable Long id, @RequestBody Map<String, Object> body) {
    return R.ok(taskFlowService.decideApproval(id, body));
  }
}
