package com.eraimp.device.engine;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eraimp.device.entity.AlarmRecordLite;
import com.eraimp.device.entity.AlarmRuleLite;
import com.eraimp.device.mapper.AlarmRecordLiteMapper;
import com.eraimp.device.mapper.AlarmRuleLiteMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

/**
 * P1 告警引擎
 * 遥测 soc → alarm_rule（rule_type=battery）阈值匹配 → alarm_record 落库
 * 同设备同规则 10 分钟内去重（内存 + 落库双重防护）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AlarmEngine {

  /** 同设备同规则去重窗口（分钟） */
  private static final long DEDUP_MINUTES = 10L;
  /** 规则缓存刷新间隔（毫秒） */
  private static final long RULE_CACHE_TTL_MS = 60_000L;

  private final AlarmRuleLiteMapper alarmRuleMapper;
  private final AlarmRecordLiteMapper alarmRecordMapper;
  private final ObjectMapper objectMapper;

  /** 规则缓存 */
  private volatile List<AlarmRuleLite> ruleCache;
  private volatile long ruleCacheLoadedAt = 0L;
  /** 同设备同规则最近触发时间 */
  private final Map<String, LocalDateTime> lastFireMap = new ConcurrentHashMap<>();

  /**
   * 处理电量遥测：匹配电池告警规则并落库告警记录
   *
   * @param deviceCode 设备编码
   * @param data       遥测JSON（pose 或 battery，含 soc 字段）
   */
  public void onBatteryTelemetry(String deviceCode, JsonNode data) {
    try {
      if (data == null || !data.has("soc") || data.get("soc").isNull()) {
        return;
      }
      double soc = data.get("soc").asDouble();
      List<AlarmRuleLite> rules = loadRules();
      if (rules.isEmpty()) {
        return;
      }
      // 取匹配到的最严格规则（阈值最小）
      AlarmRuleLite hit = rules.stream()
          .filter(r -> soc < parseThreshold(r))
          .min(Comparator.comparingDouble(this::parseThreshold))
          .orElse(null);
      if (hit == null) {
        return;
      }
      // 去重：内存 + 落库近10分钟
      String key = deviceCode + "|" + hit.getId();
      LocalDateTime now = LocalDateTime.now();
      LocalDateTime lastFire = lastFireMap.get(key);
      if (lastFire != null && lastFire.plusMinutes(DEDUP_MINUTES).isAfter(now)) {
        return;
      }
      Long recent = alarmRecordMapper.selectCount(new LambdaQueryWrapper<AlarmRecordLite>()
          .eq(AlarmRecordLite::getDeviceCode, deviceCode)
          .eq(AlarmRecordLite::getRuleId, hit.getId())
          .eq(AlarmRecordLite::getStatus, "active")
          .ge(AlarmRecordLite::getCreatedAt, now.minusMinutes(DEDUP_MINUTES)));
      if (recent != null && recent > 0) {
        lastFireMap.put(key, now);
        return;
      }
      // 落库告警（level 用表语义 warning/serious，由通知服务 DTO 映射为页面级 minor/major）
      AlarmRecordLite record = new AlarmRecordLite();
      record.setRuleId(hit.getId());
      record.setDeviceCode(deviceCode);
      record.setAlarmType("low_battery");
      record.setLevel(hit.getLevel());
      record.setTitle(String.format("巡检狗电量低于 %.0f%%", parseThreshold(hit)));
      record.setContent(String.format("设备 %s 剩余电量 %.0f%%，请安排充电或更换设备后继续任务", deviceCode, soc));
      record.setValue(BigDecimal.valueOf(soc));
      record.setThreshold(BigDecimal.valueOf(parseThreshold(hit)));
      record.setStatus("active");
      record.setTriggeredAt(now);
      record.setCreatedAt(now);
      alarmRecordMapper.insert(record);
      lastFireMap.put(key, now);
      log.info("P1告警落库: deviceCode={}, soc={}, rule={}, level={}",
          deviceCode, soc, hit.getRuleName(), hit.getLevel());
    } catch (Exception e) {
      log.warn("告警引擎处理失败: deviceCode={}, error={}", deviceCode, e.getMessage());
    }
  }

  private List<AlarmRuleLite> loadRules() {
    long now = System.currentTimeMillis();
    if (ruleCache == null || now - ruleCacheLoadedAt > RULE_CACHE_TTL_MS) {
      ruleCache = alarmRuleMapper.selectList(new LambdaQueryWrapper<AlarmRuleLite>()
          .eq(AlarmRuleLite::getRuleType, "battery")
          .eq(AlarmRuleLite::getEnabled, 1));
      ruleCacheLoadedAt = now;
    }
    return ruleCache;
  }

  private double parseThreshold(AlarmRuleLite rule) {
    try {
      JsonNode cond = objectMapper.readTree(rule.getConditionJson());
      if (cond.has("threshold")) {
        return cond.get("threshold").asDouble();
      }
    } catch (Exception e) {
      log.warn("解析告警规则条件失败: rule={}, error={}", rule.getRuleName(), e.getMessage());
    }
    return Double.MAX_VALUE;
  }
}
