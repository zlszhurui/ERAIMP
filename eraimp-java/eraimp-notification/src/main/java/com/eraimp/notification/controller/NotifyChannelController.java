package com.eraimp.notification.controller;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.notification.entity.NotifyChannel;
import com.eraimp.notification.service.NotifyFlowService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 告警通知渠道
 */
@RestController
@RequestMapping("/api/v1/alarm/notify-channels")
@RequiredArgsConstructor
public class NotifyChannelController {

  private final NotifyFlowService notifyFlowService;

  @GetMapping
  public R<PageResult<NotifyChannel>> pageChannels(@RequestParam Map<String, String> params) {
    return R.ok(notifyFlowService.pageChannels(params));
  }
}
