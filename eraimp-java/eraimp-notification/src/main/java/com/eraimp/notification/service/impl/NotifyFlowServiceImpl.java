package com.eraimp.notification.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eraimp.common.result.PageResult;
import com.eraimp.notification.entity.NotifyChannel;
import com.eraimp.notification.entity.NotifyEscalation;
import com.eraimp.notification.entity.SuppressRule;
import com.eraimp.notification.mapper.NotifyChannelMapper;
import com.eraimp.notification.mapper.NotifyEscalationMapper;
import com.eraimp.notification.mapper.SuppressRuleMapper;
import com.eraimp.notification.service.NotifyFlowService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 通知流扩展服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotifyFlowServiceImpl implements NotifyFlowService {

  private final NotifyChannelMapper notifyChannelMapper;

  private final NotifyEscalationMapper notifyEscalationMapper;

  private final SuppressRuleMapper suppressRuleMapper;

  private final ObjectMapper objectMapper = new ObjectMapper();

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
  public PageResult<NotifyChannel> pageChannels(Map<String, String> params) {
    Page<NotifyChannel> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 50));
    LambdaQueryWrapper<NotifyChannel> wrapper = new LambdaQueryWrapper<>();
    String channelType = strParam(params, "channelType");
    if (channelType != null) {
      wrapper.eq(NotifyChannel::getChannelType, channelType);
    }
    wrapper.orderByAsc(NotifyChannel::getChannelId);
    return PageResult.of(notifyChannelMapper.selectPage(page, wrapper));
  }

  @Override
  public PageResult<NotifyEscalation> pageEscalations(Map<String, String> params) {
    Page<NotifyEscalation> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 50));
    LambdaQueryWrapper<NotifyEscalation> wrapper = new LambdaQueryWrapper<>();
    wrapper.orderByAsc(NotifyEscalation::getEscId);
    return PageResult.of(notifyEscalationMapper.selectPage(page, wrapper));
  }

  @Override
  public PageResult<Map<String, Object>> pageSuppressRules(Map<String, String> params) {
    Page<SuppressRule> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 10));
    LambdaQueryWrapper<SuppressRule> wrapper = new LambdaQueryWrapper<>();
    String ruleName = strParam(params, "ruleName");
    if (ruleName != null) {
      wrapper.like(SuppressRule::getRuleName, ruleName);
    }
    String enabled = strParam(params, "enabled");
    if (enabled != null) {
      wrapper.eq(SuppressRule::getEnabled, Integer.valueOf(enabled));
    }
    wrapper.orderByAsc(SuppressRule::getRuleId);
    Page<SuppressRule> rulePage = suppressRuleMapper.selectPage(page, wrapper);

    List<Map<String, Object>> rows = rulePage.getRecords().stream().map(r -> {
      Map<String, Object> row = new LinkedHashMap<>();
      row.put("ruleId", r.getRuleId());
      row.put("ruleName", r.getRuleName());
      row.put("rootType", r.getRootType());
      row.put("suppressTypes", parseTypes(r.getSuppressTypes()));
      row.put("scope", r.getScope());
      row.put("durationMin", r.getDurationMin());
      row.put("priority", r.getPriority());
      row.put("enabled", r.getEnabled());
      row.put("hitCount", r.getHitCount());
      row.put("desc", r.getRuleDesc());
      return row;
    }).collect(java.util.stream.Collectors.toList());

    return new PageResult<>(rows, rulePage.getTotal());
  }

  /** suppressTypes JSON 数组字符串 → List */
  private List<String> parseTypes(String json) {
    if (!StringUtils.hasText(json)) {
      return java.util.Collections.emptyList();
    }
    try {
      return objectMapper.readValue(json, objectMapper.getTypeFactory()
          .constructCollectionType(List.class, String.class));
    } catch (Exception e) {
      log.warn("suppressTypes 解析失败: {}", json);
      return java.util.Collections.emptyList();
    }
  }
}
