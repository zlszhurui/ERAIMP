package com.eraimp.task.service;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.task.entity.Approval;
import com.eraimp.task.entity.ChargePolicy;
import com.eraimp.task.entity.SchedPlan;

/**
 * 任务流扩展服务：定时计划 / 任务审批 / 回充策略
 */
public interface TaskFlowService {

  PageResult<SchedPlan> pageSchedPlans(Map<String, String> params);

  SchedPlan runSchedPlan(Long id);

  PageResult<Approval> pageApprovals(Map<String, String> params);

  Approval decideApproval(Long id, Map<String, Object> body);

  PageResult<ChargePolicy> pageChargePolicies(Map<String, String> params);
}
