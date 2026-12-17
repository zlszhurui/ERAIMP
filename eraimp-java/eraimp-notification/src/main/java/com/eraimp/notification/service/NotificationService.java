package com.eraimp.notification.service;

import java.util.List;

import com.eraimp.common.result.PageResult;
import com.eraimp.notification.dto.AlarmQueryDTO;
import com.eraimp.notification.dto.AlarmRecordDTO;
import com.eraimp.notification.dto.AlarmRuleDTO;
import com.eraimp.notification.entity.NotificationConfig;

/**
 * 通知告警服务接口
 */
public interface NotificationService {

  /**
   * 分页查询告警记录
   */
  PageResult<AlarmRecordDTO> pageAlarms(AlarmQueryDTO queryDTO);

  /**
   * 查询告警详情
   */
  AlarmRecordDTO getAlarmById(Long id);

  /**
   * 确认告警
   */
  AlarmRecordDTO acknowledgeAlarm(Long id);

  /**
   * 解决告警
   */
  AlarmRecordDTO resolveAlarm(Long id);

  /**
   * 获取告警规则列表
   */
  List<AlarmRuleDTO> getAlarmRules();

  /**
   * 创建告警规则
   */
  AlarmRuleDTO createAlarmRule(AlarmRuleDTO dto);

  /**
   * 更新告警规则
   */
  AlarmRuleDTO updateAlarmRule(Long id, AlarmRuleDTO dto);

  /**
   * 获取通知配置列表
   */
  List<NotificationConfig> getNotificationConfigs();

  /**
   * 更新通知配置
   */
  NotificationConfig updateNotificationConfig(Long id, NotificationConfig config);
}
