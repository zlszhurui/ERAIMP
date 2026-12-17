package com.eraimp.notification.service;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.notification.entity.NotifyChannel;
import com.eraimp.notification.entity.NotifyEscalation;

/**
 * 通知流扩展服务：通知渠道 / 升级规则 / 抑制规则
 */
public interface NotifyFlowService {

  PageResult<NotifyChannel> pageChannels(Map<String, String> params);

  PageResult<NotifyEscalation> pageEscalations(Map<String, String> params);

  /** 抑制规则分页（suppressTypes JSON 转数组） */
  PageResult<Map<String, Object>> pageSuppressRules(Map<String, String> params);
}
