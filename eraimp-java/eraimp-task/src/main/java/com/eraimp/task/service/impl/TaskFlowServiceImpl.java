package com.eraimp.task.service.impl;

import java.time.LocalDateTime;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eraimp.common.result.PageResult;
import com.eraimp.task.entity.Approval;
import com.eraimp.task.entity.ChargePolicy;
import com.eraimp.task.entity.SchedPlan;
import com.eraimp.task.mapper.ApprovalMapper;
import com.eraimp.task.mapper.ChargePolicyMapper;
import com.eraimp.task.mapper.SchedPlanMapper;
import com.eraimp.task.service.TaskFlowService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 任务流扩展服务实现
 */
@Service
@RequiredArgsConstructor
public class TaskFlowServiceImpl implements TaskFlowService {

  private final SchedPlanMapper schedPlanMapper;

  private final ApprovalMapper approvalMapper;

  private final ChargePolicyMapper chargePolicyMapper;

  private static int intParam(Map<String, String> params, String key, int def) {
    if (params == null || params.get(key) == null || params.get(key).isEmpty()) {
      return def;
    }
    try {
      return Integer.parseInt(params.get(key));
    } catch (NumberFormatException e) {
      return def;
    }
  }

  private static String strParam(Map<String, String> params, String key) {
    if (params == null) {
      return null;
    }
    String v = params.get(key);
    return StringUtils.hasText(v) ? v : null;
  }

  @Override
  public PageResult<SchedPlan> pageSchedPlans(Map<String, String> params) {
    Page<SchedPlan> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 10));
    LambdaQueryWrapper<SchedPlan> wrapper = new LambdaQueryWrapper<>();
    String planName = strParam(params, "planName");
    if (planName != null) {
      wrapper.like(SchedPlan::getPlanName, planName);
    }
    String enabled = strParam(params, "enabled");
    if (enabled != null) {
      wrapper.eq(SchedPlan::getEnabled, Integer.valueOf(enabled));
    }
    wrapper.orderByAsc(SchedPlan::getPlanId);
    return PageResult.of(schedPlanMapper.selectPage(page, wrapper));
  }

  @Override
  public SchedPlan runSchedPlan(Long id) {
    SchedPlan plan = schedPlanMapper.selectById(id);
    if (plan != null) {
      plan.setLastRunTime(LocalDateTime.now());
      plan.setLastRunResult("success");
      schedPlanMapper.updateById(plan);
    }
    return plan;
  }

  @Override
  public PageResult<Approval> pageApprovals(Map<String, String> params) {
    Page<Approval> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 10));
    LambdaQueryWrapper<Approval> wrapper = new LambdaQueryWrapper<>();
    String status = strParam(params, "status");
    if (status != null) {
      wrapper.eq(Approval::getStatus, status);
    }
    wrapper.orderByDesc(Approval::getApprovalId);
    return PageResult.of(approvalMapper.selectPage(page, wrapper));
  }

  @Override
  public Approval decideApproval(Long id, Map<String, Object> body) {
    Approval approval = approvalMapper.selectById(id);
    if (approval == null) {
      throw new IllegalArgumentException("审批单不存在: " + id);
    }
    boolean approved = Boolean.parseBoolean(String.valueOf(body.get("approved")));
    approval.setStatus(approved ? "approved" : "rejected");
    approval.setApprover(body.get("approver") == null ? "admin" : String.valueOf(body.get("approver")));
    approval.setDecideTime(LocalDateTime.now());
    approval.setOpinion(body.get("opinion") == null ? null : String.valueOf(body.get("opinion")));
    approvalMapper.updateById(approval);
    return approval;
  }

  @Override
  public PageResult<ChargePolicy> pageChargePolicies(Map<String, String> params) {
    Page<ChargePolicy> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 50));
    LambdaQueryWrapper<ChargePolicy> wrapper = new LambdaQueryWrapper<>();
    wrapper.orderByAsc(ChargePolicy::getPolicyId);
    return PageResult.of(chargePolicyMapper.selectPage(page, wrapper));
  }
}
