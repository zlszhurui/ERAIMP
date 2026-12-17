package com.eraimp.notification.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.eraimp.common.exception.BusinessException;
import com.eraimp.common.result.PageResult;
import com.eraimp.notification.convert.NotificationConvert;
import com.eraimp.notification.dto.AlarmQueryDTO;
import com.eraimp.notification.dto.AlarmRecordDTO;
import com.eraimp.notification.dto.AlarmRuleDTO;
import com.eraimp.notification.entity.AlarmRecord;
import com.eraimp.notification.entity.AlarmRule;
import com.eraimp.notification.entity.NotificationConfig;
import com.eraimp.notification.mapper.AlarmRecordMapper;
import com.eraimp.notification.mapper.AlarmRuleMapper;
import com.eraimp.notification.mapper.NotificationConfigMapper;
import com.eraimp.notification.service.NotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 通知告警服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

  private final AlarmRecordMapper alarmRecordMapper;
  private final AlarmRuleMapper alarmRuleMapper;
  private final NotificationConfigMapper notificationConfigMapper;
  private final NotificationConvert notificationConvert;
  private final JdbcTemplate jdbcTemplate;

  /** 页面级别 → 落库 severity */
  private static String levelToSeverity(String level) {
    if (level == null) {
      return null;
    }
    switch (level) {
      case "critical": return "error";
      case "major": return "serious";
      case "minor": return "warning";
      case "info": return "info";
      default: return level;
    }
  }

  /** 落库 severity → 页面级别 */
  private static String severityToLevel(String severity) {
    if (severity == null) {
      return null;
    }
    switch (severity) {
      case "error": return "critical";
      case "serious": return "major";
      case "warning": return "minor";
      case "info": return "info";
      default: return severity;
    }
  }

  /** 批量填充设备名称（device 表 device_code → device_name） */
  private java.util.Map<String, String> loadDeviceNameMap(java.util.List<AlarmRecord> records) {
    java.util.Map<String, String> nameMap = new java.util.HashMap<>();
    java.util.Set<String> codes = new java.util.HashSet<>();
    for (AlarmRecord r : records) {
      if (StringUtils.hasText(r.getDeviceCode())) {
        codes.add(r.getDeviceCode());
      }
    }
    if (codes.isEmpty()) {
      return nameMap;
    }
    String inClause = String.join(",", codes.stream()
        .map(c -> "'" + c.replace("'", "''") + "'").collect(java.util.stream.Collectors.toList()));
    try {
      jdbcTemplate.query("SELECT device_code, device_name FROM device WHERE device_code IN (" + inClause
          + ") AND is_deleted = 0", rs -> {
        nameMap.put(rs.getString("device_code"), rs.getString("device_name"));
      });
    } catch (Exception e) {
      log.warn("查询设备名称失败: {}", e.getMessage());
    }
    return nameMap;
  }

  // ==================== 告警记录 ====================

  @Override
  public PageResult<AlarmRecordDTO> pageAlarms(AlarmQueryDTO queryDTO) {
    Page<AlarmRecord> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

    // 页面 level 转落库 severity 后过滤
    String severity = StringUtils.hasText(queryDTO.getLevel())
        ? levelToSeverity(queryDTO.getLevel())
        : queryDTO.getSeverity();

    LambdaQueryWrapper<AlarmRecord> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(StringUtils.hasText(queryDTO.getAlarmType()),
            AlarmRecord::getAlarmType, queryDTO.getAlarmType())
        .eq(StringUtils.hasText(severity),
            AlarmRecord::getSeverity, severity)
        .eq(StringUtils.hasText(queryDTO.getStatus()),
            AlarmRecord::getStatus, queryDTO.getStatus())
        .eq(queryDTO.getDeviceId() != null,
            AlarmRecord::getDeviceId, queryDTO.getDeviceId())
        .orderByDesc(AlarmRecord::getTriggeredAt);

    IPage<AlarmRecord> alarmPage = alarmRecordMapper.selectPage(page, wrapper);

    java.util.Map<String, String> deviceNames = loadDeviceNameMap(alarmPage.getRecords());

    List<AlarmRecordDTO> dtoList = alarmPage.getRecords().stream()
        .map(r -> {
          AlarmRecordDTO dto = notificationConvert.toRecordDTO(r);
          dto.setLevel(severityToLevel(r.getSeverity()));
          if (dto.getDeviceName() == null) {
            dto.setDeviceName(deviceNames.getOrDefault(r.getDeviceCode(),
                r.getDeviceCode() != null ? r.getDeviceCode() : "未知设备"));
          }
          return dto;
        })
        .collect(Collectors.toList());

    return new PageResult<>(dtoList, alarmPage.getTotal());
  }

  @Override
  public AlarmRecordDTO getAlarmById(Long id) {
    AlarmRecord record = alarmRecordMapper.selectById(id);
    if (record == null) {
      throw new BusinessException(404, "告警记录不存在: " + id);
    }
    return notificationConvert.toRecordDTO(record);
  }

  @Override
  public AlarmRecordDTO acknowledgeAlarm(Long id) {
    AlarmRecord record = alarmRecordMapper.selectById(id);
    if (record == null) {
      throw new BusinessException(404, "告警记录不存在: " + id);
    }

    if (!"active".equals(record.getStatus())) {
      throw new BusinessException(400, "告警记录当前状态不允许确认: " + record.getStatus());
    }

    record.setStatus("acknowledged");
    record.setAcknowledgedAt(LocalDateTime.now());
    alarmRecordMapper.updateById(record);
    log.info("确认告警成功: id={}", id);

    return notificationConvert.toRecordDTO(record);
  }

  @Override
  public AlarmRecordDTO resolveAlarm(Long id) {
    AlarmRecord record = alarmRecordMapper.selectById(id);
    if (record == null) {
      throw new BusinessException(404, "告警记录不存在: " + id);
    }

    if ("resolved".equals(record.getStatus())) {
      throw new BusinessException(400, "告警记录已解决，无需重复操作");
    }

    record.setStatus("resolved");
    record.setResolvedAt(LocalDateTime.now());
    if (record.getAcknowledgedAt() == null) {
      record.setAcknowledgedAt(LocalDateTime.now());
    }
    alarmRecordMapper.updateById(record);
    log.info("解决告警成功: id={}", id);

    return notificationConvert.toRecordDTO(record);
  }

  // ==================== 告警规则 ====================

  @Override
  public List<AlarmRuleDTO> getAlarmRules() {
    LambdaQueryWrapper<AlarmRule> wrapper = new LambdaQueryWrapper<>();
    wrapper.orderByDesc(AlarmRule::getCreatedAt);

    List<AlarmRule> rules = alarmRuleMapper.selectList(wrapper);

    return rules.stream()
        .map(notificationConvert::toRuleDTO)
        .collect(Collectors.toList());
  }

  @Override
  public AlarmRuleDTO createAlarmRule(AlarmRuleDTO dto) {
    // 检查规则编码是否重复
    LambdaQueryWrapper<AlarmRule> checkWrapper = new LambdaQueryWrapper<>();
    checkWrapper.eq(AlarmRule::getRuleCode, dto.getRuleCode());
    Long count = alarmRuleMapper.selectCount(checkWrapper);
    if (count > 0) {
      throw new BusinessException(400, "告警规则编码已存在: " + dto.getRuleCode());
    }

    AlarmRule rule = notificationConvert.toRuleEntity(dto);
    if (rule.getStatus() == null) {
      rule.setStatus("active");
    }
    if (rule.getNotificationEnabled() == null) {
      rule.setNotificationEnabled(1);
    }

    alarmRuleMapper.insert(rule);
    log.info("创建告警规则成功: ruleCode={}", rule.getRuleCode());

    return notificationConvert.toRuleDTO(rule);
  }

  @Override
  public AlarmRuleDTO updateAlarmRule(Long id, AlarmRuleDTO dto) {
    AlarmRule existing = alarmRuleMapper.selectById(id);
    if (existing == null) {
      throw new BusinessException(404, "告警规则不存在: " + id);
    }

    dto.setId(id);
    AlarmRule rule = notificationConvert.toRuleEntity(dto);
    rule.setId(id);
    alarmRuleMapper.updateById(rule);
    log.info("更新告警规则成功: id={}", id);

    AlarmRule updated = alarmRuleMapper.selectById(id);
    return notificationConvert.toRuleDTO(updated);
  }

  // ==================== 通知配置 ====================

  @Override
  public List<NotificationConfig> getNotificationConfigs() {
    LambdaQueryWrapper<NotificationConfig> wrapper = new LambdaQueryWrapper<>();
    wrapper.orderByDesc(NotificationConfig::getCreatedAt);

    return notificationConfigMapper.selectList(wrapper);
  }

  @Override
  public NotificationConfig updateNotificationConfig(Long id, NotificationConfig config) {
    NotificationConfig existing = notificationConfigMapper.selectById(id);
    if (existing == null) {
      throw new BusinessException(404, "通知配置不存在: " + id);
    }

    config.setId(id);
    notificationConfigMapper.updateById(config);
    log.info("更新通知配置成功: id={}", id);

    return notificationConfigMapper.selectById(id);
  }
}
