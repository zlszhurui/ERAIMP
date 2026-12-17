package com.eraimp.notification.convert;

import org.mapstruct.Mapper;

import com.eraimp.notification.dto.AlarmRecordDTO;
import com.eraimp.notification.dto.AlarmRuleDTO;
import com.eraimp.notification.entity.AlarmRecord;
import com.eraimp.notification.entity.AlarmRule;

/**
 * 通知告警对象转换器
 */
@Mapper(componentModel = "spring")
public interface NotificationConvert {

  /**
   * 告警规则实体转DTO
   */
  AlarmRuleDTO toRuleDTO(AlarmRule alarmRule);

  /**
   * 告警规则DTO转实体
   */
  AlarmRule toRuleEntity(AlarmRuleDTO dto);

  /**
   * 告警记录实体转DTO（字段名对齐告警列表页）
   */
  @org.mapstruct.Mapping(source = "alarmTitle", target = "title")
  @org.mapstruct.Mapping(source = "alarmContent", target = "content")
  @org.mapstruct.Mapping(source = "triggeredAt", target = "triggerTime")
  AlarmRecordDTO toRecordDTO(AlarmRecord alarmRecord);
}
