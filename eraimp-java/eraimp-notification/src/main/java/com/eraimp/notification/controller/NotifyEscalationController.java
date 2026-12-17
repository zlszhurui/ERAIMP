package com.eraimp.notification.controller;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.notification.entity.NotifyEscalation;
import com.eraimp.notification.service.NotifyFlowService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 告警通知升级规则
 */
@RestController
@RequestMapping("/api/v1/alarm/notify-escalations")
@RequiredArgsConstructor
public class NotifyEscalationController {

  private final NotifyFlowService notifyFlowService;

  @GetMapping
  public R<PageResult<NotifyEscalation>> pageEscalations(@RequestParam Map<String, String> params) {
    return R.ok(notifyFlowService.pageEscalations(params));
  }
}
