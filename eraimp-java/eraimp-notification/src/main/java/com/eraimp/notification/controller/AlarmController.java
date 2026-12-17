package com.eraimp.notification.controller;

import java.util.List;

import javax.validation.Valid;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.notification.dto.AlarmQueryDTO;
import com.eraimp.notification.dto.AlarmRecordDTO;
import com.eraimp.notification.dto.AlarmRuleDTO;
import com.eraimp.notification.entity.NotificationConfig;
import com.eraimp.notification.service.NotificationService;

import lombok.RequiredArgsConstructor;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 通知告警控制器
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Validated
public class AlarmController {

  private final NotificationService notificationService;

  // ==================== 告警记录 ====================

  /**
   * 分页查询告警记录
   */
  @GetMapping("/alarms")
  public R<PageResult<AlarmRecordDTO>> pageAlarms(AlarmQueryDTO queryDTO) {
    PageResult<AlarmRecordDTO> result = notificationService.pageAlarms(queryDTO);
    return R.ok(result);
  }

  /**
   * 查询告警详情
   */
  @GetMapping("/alarms/{id}")
  public R<AlarmRecordDTO> getAlarmById(@PathVariable Long id) {
    AlarmRecordDTO dto = notificationService.getAlarmById(id);
    return R.ok(dto);
  }

  /**
   * 确认告警
   */
  @PutMapping("/alarms/{id}/acknowledge")
  public R<AlarmRecordDTO> acknowledgeAlarm(@PathVariable Long id) {
    AlarmRecordDTO dto = notificationService.acknowledgeAlarm(id);
    return R.ok(dto);
  }

  /**
   * 解决告警
   */
  @PutMapping("/alarms/{id}/resolve")
  public R<AlarmRecordDTO> resolveAlarm(@PathVariable Long id) {
    AlarmRecordDTO dto = notificationService.resolveAlarm(id);
    return R.ok(dto);
  }

  // ==================== 告警规则 ====================

  /**
   * 获取告警规则列表
   */
  @GetMapping("/alarm-rules")
  public R<List<AlarmRuleDTO>> getAlarmRules() {
    List<AlarmRuleDTO> rules = notificationService.getAlarmRules();
    return R.ok(rules);
  }

  /**
   * 创建告警规则
   */
  @PostMapping("/alarm-rules")
  public R<AlarmRuleDTO> createAlarmRule(@Valid @RequestBody AlarmRuleDTO dto) {
    AlarmRuleDTO result = notificationService.createAlarmRule(dto);
    return R.ok(result);
  }

  /**
   * 更新告警规则
   */
  @PutMapping("/alarm-rules/{id}")
  public R<AlarmRuleDTO> updateAlarmRule(@PathVariable Long id, @RequestBody AlarmRuleDTO dto) {
    AlarmRuleDTO result = notificationService.updateAlarmRule(id, dto);
    return R.ok(result);
  }

  // ==================== 通知配置 ====================

  /**
   * 获取通知配置列表
   */
  @GetMapping("/notification/configs")
  public R<List<NotificationConfig>> getNotificationConfigs() {
    List<NotificationConfig> configs = notificationService.getNotificationConfigs();
    return R.ok(configs);
  }

  /**
   * 更新通知配置
   */
  @PutMapping("/notification/configs/{id}")
  public R<NotificationConfig> updateNotificationConfig(@PathVariable Long id,
                                                        @RequestBody NotificationConfig config) {
    NotificationConfig result = notificationService.updateNotificationConfig(id, config);
    return R.ok(result);
  }
}
