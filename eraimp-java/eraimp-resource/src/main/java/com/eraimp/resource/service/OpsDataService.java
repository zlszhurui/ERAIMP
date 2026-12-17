package com.eraimp.resource.service;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.resource.entity.AiInspection;
import com.eraimp.resource.entity.ApiKey;
import com.eraimp.resource.entity.Tenant;

/**
 * 运营数据扩展服务：AI巡检 / 开放平台 / 租户 / 运营看板
 */
public interface OpsDataService {

  PageResult<AiInspection> pageAiInspections(Map<String, String> params);

  /** 模型分页（scenes JSON 转数组） */
  PageResult<Map<String, Object>> pageAiModels(Map<String, String> params);

  /** Webhook 分页（events JSON 转数组） */
  PageResult<Map<String, Object>> pageWebhooks(Map<String, String> params);

  PageResult<ApiKey> pageApiKeys(Map<String, String> params);

  /** 新增 Webhook */
  Map<String, Object> createWebhook(Map<String, Object> body);

  /** 更新 Webhook */
  Map<String, Object> updateWebhook(Long hookId, Map<String, Object> body);

  /** 删除 Webhook */
  void deleteWebhook(Long hookId);

  /** Webhook 启用/暂停 */
  Map<String, Object> toggleWebhook(Long hookId, boolean active);

  /** 生成 API 密钥（AK 随机生成，SK 仅返回一次） */
  Map<String, Object> createApiKey(Map<String, Object> body);

  /** 吊销 API 密钥 */
  void revokeApiKey(Long keyId);

  PageResult<Tenant> pageTenants(Map<String, String> params);

  /** 运营看板聚合统计 */
  Map<String, Object> getOperationStats(int days);
}
