package com.eraimp.scheduling.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.eraimp.scheduling.entity.SchedulingRecord;

/**
 * 调度记录Mapper
 */
public interface SchedulingRecordMapper extends BaseMapper<SchedulingRecord> {

  /** 设备编码/名称映射（device 表全量，eraimp 同库） */
  @Select("SELECT id, device_code, device_name FROM device")
  List<Map<String, Object>> selectDeviceRefs();

  /** 任务编号映射（task_definition 全量） */
  @Select("SELECT id, task_code FROM task_definition")
  List<Map<String, Object>> selectTaskCodes();
}
