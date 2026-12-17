package com.eraimp.resource.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eraimp.common.result.PageResult;
import com.eraimp.resource.entity.AiInspection;
import com.eraimp.resource.entity.AiModel;
import com.eraimp.resource.entity.ApiKey;
import com.eraimp.resource.entity.Tenant;
import com.eraimp.resource.entity.Webhook;
import com.eraimp.resource.mapper.AiInspectionMapper;
import com.eraimp.resource.mapper.AiModelMapper;
import com.eraimp.resource.mapper.ApiKeyMapper;
import com.eraimp.resource.mapper.TenantMapper;
import com.eraimp.resource.mapper.WebhookMapper;
import com.eraimp.resource.service.OpsDataService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 运营数据扩展服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OpsDataServiceImpl implements OpsDataService {

  private final AiInspectionMapper aiInspectionMapper;

  private final AiModelMapper aiModelMapper;

  private final WebhookMapper webhookMapper;

  private final ApiKeyMapper apiKeyMapper;

  private final TenantMapper tenantMapper;

  private final JdbcTemplate jdbcTemplate;

  private final ObjectMapper objectMapper = new ObjectMapper();

  private static final Map<String, String> ALARM_TYPE_LABEL;

  static {
    Map<String, String> labels = new java.util.HashMap<>();
    labels.put("device_fault", "设备故障");
    labels.put("low_battery", "低电量");
    labels.put("temperature", "温度异常");
    labels.put("position", "定位异常");
    labels.put("communication", "通信中断");
    labels.put("task", "任务异常");
    labels.put("other", "其他");
    ALARM_TYPE_LABEL = java.util.Collections.unmodifiableMap(labels);
  }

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

  // ==================== AI 巡检 ====================

  @Override
  public PageResult<AiInspection> pageAiInspections(Map<String, String> params) {
    Page<AiInspection> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 10));
    LambdaQueryWrapper<AiInspection> wrapper = new LambdaQueryWrapper<>();
    String deviceCode = strParam(params, "deviceCode");
    if (deviceCode != null) {
      wrapper.eq(AiInspection::getDeviceCode, deviceCode);
    }
    String scene = strParam(params, "scene");
    if (scene != null) {
      wrapper.eq(AiInspection::getScene, scene);
    }
    String result = strParam(params, "result");
    if (result != null) {
      wrapper.eq(AiInspection::getResult, result);
    }
    wrapper.orderByDesc(AiInspection::getImageTime);
    return PageResult.of(aiInspectionMapper.selectPage(page, wrapper));
  }

  @Override
  public PageResult<Map<String, Object>> pageAiModels(Map<String, String> params) {
    Page<AiModel> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 50));
    LambdaQueryWrapper<AiModel> wrapper = new LambdaQueryWrapper<>();
    wrapper.orderByAsc(AiModel::getModelId);
    Page<AiModel> modelPage = aiModelMapper.selectPage(page, wrapper);
    List<Map<String, Object>> rows = modelPage.getRecords().stream().map(m -> {
      Map<String, Object> row = new LinkedHashMap<>();
      row.put("modelId", m.getModelId());
      row.put("modelName", m.getModelName());
      row.put("endpoint", m.getEndpoint());
      row.put("scenes", parseJsonArray(m.getScenes()));
      row.put("status", m.getStatus());
      row.put("todayCalls", m.getTodayCalls());
      row.put("avgMs", m.getAvgMs());
      row.put("remark", m.getRemark());
      return row;
    }).collect(java.util.stream.Collectors.toList());
    return new PageResult<>(rows, modelPage.getTotal());
  }

  // ==================== 开放平台 ====================

  @Override
  public PageResult<Map<String, Object>> pageWebhooks(Map<String, String> params) {
    Page<Webhook> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 10));
    LambdaQueryWrapper<Webhook> wrapper = new LambdaQueryWrapper<>();
    String name = strParam(params, "name");
    if (name != null) {
      wrapper.like(Webhook::getName, name);
    }
    wrapper.orderByAsc(Webhook::getHookId);
    Page<Webhook> hookPage = webhookMapper.selectPage(page, wrapper);
    List<Map<String, Object>> rows = hookPage.getRecords().stream().map(h -> {
      Map<String, Object> row = new LinkedHashMap<>();
      row.put("hookId", h.getHookId());
      row.put("name", h.getName());
      row.put("url", h.getUrl());
      row.put("events", parseJsonArray(h.getEvents()));
      row.put("secret", h.getSecret());
      row.put("status", h.getStatus());
      row.put("todayPushed", h.getTodayPushed());
      row.put("lastPushTime", h.getLastPushTime());
      row.put("lastCode", h.getLastCode());
      return row;
    }).collect(java.util.stream.Collectors.toList());
    return new PageResult<>(rows, hookPage.getTotal());
  }

  @Override
  public PageResult<ApiKey> pageApiKeys(Map<String, String> params) {
    Page<ApiKey> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 10));
    LambdaQueryWrapper<ApiKey> wrapper = new LambdaQueryWrapper<>();
    String name = strParam(params, "name");
    if (name != null) {
      wrapper.like(ApiKey::getName, name);
    }
    wrapper.orderByAsc(ApiKey::getKeyId);
    return PageResult.of(apiKeyMapper.selectPage(page, wrapper));
  }

  @Override
  public Map<String, Object> createWebhook(Map<String, Object> body) {
    Webhook hook = new Webhook();
    hook.setName(strBody(body, "name"));
    hook.setUrl(strBody(body, "url"));
    hook.setEvents(toJsonArray(body.get("events")));
    hook.setSecret(strBody(body, "secret"));
    hook.setStatus("active");
    hook.setTodayPushed(0);
    webhookMapper.insert(hook);
    return webhookToRow(hook);
  }

  @Override
  public Map<String, Object> updateWebhook(Long hookId, Map<String, Object> body) {
    Webhook hook = webhookMapper.selectById(hookId);
    if (hook == null) {
      throw new com.eraimp.common.exception.BusinessException(404, "Webhook 不存在: " + hookId);
    }
    if (body.containsKey("name")) {
      hook.setName(strBody(body, "name"));
    }
    if (body.containsKey("url")) {
      hook.setUrl(strBody(body, "url"));
    }
    if (body.containsKey("events")) {
      hook.setEvents(toJsonArray(body.get("events")));
    }
    if (body.containsKey("secret")) {
      hook.setSecret(strBody(body, "secret"));
    }
    webhookMapper.updateById(hook);
    return webhookToRow(hook);
  }

  @Override
  public void deleteWebhook(Long hookId) {
    webhookMapper.deleteById(hookId);
  }

  @Override
  public Map<String, Object> toggleWebhook(Long hookId, boolean active) {
    Webhook hook = webhookMapper.selectById(hookId);
    if (hook == null) {
      throw new com.eraimp.common.exception.BusinessException(404, "Webhook 不存在: " + hookId);
    }
    hook.setStatus(active ? "active" : "paused");
    webhookMapper.updateById(hook);
    return webhookToRow(hook);
  }

  @Override
  public Map<String, Object> createApiKey(Map<String, Object> body) {
    ApiKey key = new ApiKey();
    key.setName(strBody(body, "name"));
    key.setScope(strBody(body, "scope"));
    key.setExpireTime(strBody(body, "expireTime"));
    key.setStatus("active");
    key.setTodayCalls(0);
    // AK 随机生成；SK 仅本次返回，不入库明文（演示环境从简）
    String ak = "ak_" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    String sk = "sk_" + java.util.UUID.randomUUID().toString().replace("-", "");
    key.setAk(ak);
    apiKeyMapper.insert(key);
    Map<String, Object> row = new LinkedHashMap<>();
    row.put("keyId", key.getKeyId());
    row.put("name", key.getName());
    row.put("ak", ak);
    row.put("sk", sk);
    row.put("scope", key.getScope());
    row.put("expireTime", key.getExpireTime());
    row.put("status", key.getStatus());
    return row;
  }

  @Override
  public void revokeApiKey(Long keyId) {
    ApiKey key = apiKeyMapper.selectById(keyId);
    if (key == null) {
      throw new com.eraimp.common.exception.BusinessException(404, "密钥不存在: " + keyId);
    }
    key.setStatus("revoked");
    apiKeyMapper.updateById(key);
  }

  /** body 取字符串（null → null） */
  private String strBody(Map<String, Object> body, String key) {
    Object v = body.get(key);
    return v == null ? null : String.valueOf(v);
  }

  /** List → JSON 数组字符串 */
  private String toJsonArray(Object value) {
    if (value == null) {
      return "[]";
    }
    if (value instanceof java.util.Collection) {
      try {
        return objectMapper.writeValueAsString(value);
      } catch (Exception e) {
        log.warn("JSON 数组序列化失败: {}", value);
        return "[]";
      }
    }
    return String.valueOf(value);
  }

  /** Webhook 实体 → 行 Map（events 转数组） */
  private Map<String, Object> webhookToRow(Webhook h) {
    Map<String, Object> row = new LinkedHashMap<>();
    row.put("hookId", h.getHookId());
    row.put("name", h.getName());
    row.put("url", h.getUrl());
    row.put("events", parseJsonArray(h.getEvents()));
    row.put("secret", h.getSecret());
    row.put("status", h.getStatus());
    row.put("todayPushed", h.getTodayPushed());
    row.put("lastPushTime", h.getLastPushTime());
    row.put("lastCode", h.getLastCode());
    return row;
  }

  // ==================== 租户 ====================

  @Override
  public PageResult<Tenant> pageTenants(Map<String, String> params) {
    Page<Tenant> page = new Page<>(intParam(params, "pageNum", 1), intParam(params, "pageSize", 10));
    LambdaQueryWrapper<Tenant> wrapper = new LambdaQueryWrapper<>();
    String tenantName = strParam(params, "tenantName");
    if (tenantName != null) {
      wrapper.like(Tenant::getTenantName, tenantName);
    }
    String status = strParam(params, "status");
    if (status != null) {
      wrapper.eq(Tenant::getStatus, status);
    }
    wrapper.orderByAsc(Tenant::getTenantId);
    return PageResult.of(tenantMapper.selectPage(page, wrapper));
  }

  // ==================== 运营看板 ====================

  @Override
  public Map<String, Object> getOperationStats(int days) {
    if (days <= 0) {
      days = 14;
    }
    Map<String, Object> stats = new LinkedHashMap<>();
    stats.put("kpi", buildKpi(days));
    stats.put("taskTrend", buildTaskTrend(days));
    stats.put("deviceUsage", buildDeviceUsage(days));
    stats.put("alarmDist", buildAlarmDist());
    return stats;
  }

  private Map<String, Object> buildKpi(int days) {
    Map<String, Object> kpi = new LinkedHashMap<>();
    try {
      Integer totalDevices = jdbcTemplate.queryForObject(
          "SELECT COUNT(*) FROM device WHERE is_deleted = 0", Integer.class);
      Integer activeDevices = jdbcTemplate.queryForObject(
          "SELECT COUNT(*) FROM device WHERE is_deleted = 0 AND status IN ('online', 'running')", Integer.class);
      long[] taskStat = countTasks(LocalDate.now().minusDays(days).atStartOfDay());
      long total = taskStat[0];
      long success = taskStat[1];
      long failed = taskStat[2];

      kpi.put("totalDevices", totalDevices == null ? 0 : totalDevices);
      kpi.put("activeDevices", activeDevices == null ? 0 : activeDevices);
      double utilization = (totalDevices != null && totalDevices > 0)
          ? BigDecimal.valueOf(activeDevices == null ? 0 : activeDevices)
              .multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(totalDevices), 1, RoundingMode.HALF_UP)
              .doubleValue()
          : 0.0;
      kpi.put("utilization", utilization);
      double successRate = (success + failed) > 0
          ? BigDecimal.valueOf(success).multiply(BigDecimal.valueOf(100))
              .divide(BigDecimal.valueOf(success + failed), 1, RoundingMode.HALF_UP).doubleValue()
          : 100.0;
      kpi.put("taskSuccessRate", successRate);
    } catch (Exception e) {
      log.warn("运营看板 KPI 聚合失败: {}", e.getMessage());
      kpi.put("totalDevices", 0);
      kpi.put("activeDevices", 0);
      kpi.put("utilization", 0.0);
      kpi.put("taskSuccessRate", 100.0);
    }
    // 暂无直接数据源的指标，给出场默认值
    kpi.put("mtbfHours", 312);
    kpi.put("mttrHours", 2.4);
    kpi.put("chargeRatio", 18.2);
    return kpi;
  }

  private Map<String, Object> buildTaskTrend(int days) {
    Map<String, Object> trend = new LinkedHashMap<>();
    List<String> dayList = new ArrayList<>();
    List<Long> totalList = new ArrayList<>();
    List<Long> successList = new ArrayList<>();
    List<Long> failedList = new ArrayList<>();
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");
    try {
      Map<String, long[]> byDay = new LinkedHashMap<>();
      for (int i = days - 1; i >= 0; i--) {
        byDay.put(LocalDate.now().minusDays(i).format(fmt), new long[3]);
      }
      jdbcTemplate.query(
          "SELECT DATE_FORMAT(created_at, '%m-%d') AS d, status, COUNT(*) AS cnt FROM task_execution "
              + "WHERE created_at >= ? AND is_deleted = 0 GROUP BY d, status",
          rs -> {
            String d = rs.getString("d");
            long[] arr = byDay.get(d);
            if (arr == null) {
              return;
            }
            String status = rs.getString("status");
            long cnt = rs.getLong("cnt");
            arr[0] += cnt;
            if ("completed".equals(status)) {
              arr[1] += cnt;
            } else if ("failed".equals(status)) {
              arr[2] += cnt;
            }
          }, LocalDate.now().minusDays(days).atStartOfDay());
      byDay.forEach((d, arr) -> {
        dayList.add(d);
        totalList.add(arr[0]);
        successList.add(arr[1]);
        failedList.add(arr[2]);
      });
    } catch (Exception e) {
      log.warn("运营看板任务趋势聚合失败: {}", e.getMessage());
    }
    trend.put("days", dayList);
    trend.put("total", totalList);
    trend.put("success", successList);
    trend.put("failed", failedList);
    return trend;
  }

  private List<Map<String, Object>> buildDeviceUsage(int days) {
    List<Map<String, Object>> usage = new ArrayList<>();
    try {
      List<Map<String, Object>> rows = jdbcTemplate.queryForList(
          "SELECT d.device_code AS code, COUNT(te.id) AS cnt FROM device d "
              + "LEFT JOIN task_execution te ON te.device_id = d.id AND te.created_at >= ? AND te.is_deleted = 0 "
              + "WHERE d.is_deleted = 0 GROUP BY d.device_code ORDER BY cnt DESC",
          LocalDate.now().minusDays(days).atStartOfDay());
      long max = 1;
      for (Map<String, Object> row : rows) {
        long cnt = ((Number) row.get("cnt")).longValue();
        if (cnt > max) {
          max = cnt;
        }
      }
      for (Map<String, Object> row : rows) {
        long cnt = ((Number) row.get("cnt")).longValue();
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("name", row.get("code"));
        // 归一化为 20~90 的利用率参考值
        int value = cnt == 0 ? 0 : (int) Math.round(20 + 70.0 * cnt / max);
        item.put("value", value);
        usage.add(item);
      }
    } catch (Exception e) {
      log.warn("运营看板设备利用率聚合失败: {}", e.getMessage());
    }
    return usage;
  }

  private List<Map<String, Object>> buildAlarmDist() {
    List<Map<String, Object>> dist = new ArrayList<>();
    try {
      Map<String, Long> byType = new LinkedHashMap<>();
      jdbcTemplate.query("SELECT alarm_type, COUNT(*) AS cnt FROM alarm_record GROUP BY alarm_type", rs -> {
        String type = rs.getString("alarm_type");
        byType.put(type == null ? "other" : type, rs.getLong("cnt"));
      });
      byType.entrySet().stream()
          .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
          .forEach(e -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", ALARM_TYPE_LABEL.getOrDefault(e.getKey(), e.getKey()));
            item.put("value", e.getValue());
            dist.add(item);
          });
    } catch (Exception e) {
      log.warn("运营看板告警分布聚合失败: {}", e.getMessage());
    }
    return dist;
  }

  /** 近 N 天任务计数：[总数, 成功, 失败] */
  private long[] countTasks(LocalDateTime since) {
    long[] stat = new long[3];
    jdbcTemplate.query(
        "SELECT status, COUNT(*) AS cnt FROM task_execution WHERE created_at >= ? AND is_deleted = 0 GROUP BY status",
        rs -> {
          long cnt = rs.getLong("cnt");
          String status = rs.getString("status");
          stat[0] += cnt;
          if ("completed".equals(status)) {
            stat[1] += cnt;
          } else if ("failed".equals(status)) {
            stat[2] += cnt;
          }
        }, since);
    return stat;
  }

  private List<String> parseJsonArray(String json) {
    if (!StringUtils.hasText(json)) {
      return java.util.Collections.emptyList();
    }
    try {
      return objectMapper.readValue(json,
          objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
    } catch (Exception e) {
      log.warn("JSON 数组解析失败: {}", json);
      return java.util.Collections.emptyList();
    }
  }
}
