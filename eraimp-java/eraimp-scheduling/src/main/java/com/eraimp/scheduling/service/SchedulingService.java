package com.eraimp.scheduling.service;

import java.util.List;

import com.eraimp.common.base.PageParam;
import com.eraimp.common.result.PageResult;
import com.eraimp.scheduling.dto.DeviceScoreDTO;
import com.eraimp.scheduling.dto.SchedulingRequestDTO;
import com.eraimp.scheduling.dto.WeightConfigDTO;
import com.eraimp.scheduling.entity.SchedulingRecord;

/**
 * 调度服务接口
 */
public interface SchedulingService {

  /**
   * 候选设备评分
   *
   * @param requestDTO 调度请求
   * @return 设备评分列表（按评分降序）
   */
  List<DeviceScoreDTO> scoreCandidates(SchedulingRequestDTO requestDTO);

  /**
   * 获取权重配置列表
   *
   * @return 权重配置列表
   */
  List<WeightConfigDTO> getWeightConfigs();

  /**
   * 更新权重配置
   *
   * @param id  权重ID
   * @param dto 权重配置DTO
   * @return 更新后的权重配置
   */
  WeightConfigDTO updateWeight(Long id, WeightConfigDTO dto);

  /**
   * 分页查询调度记录（支持 taskId / deviceId 筛选，回填设备与任务信息）
   *
   * @param pageParam 分页参数
   * @param taskId 任务ID（可空）
   * @param deviceId 设备ID（可空）
   * @return 调度记录分页结果
   */
  PageResult<SchedulingRecord> pageRecords(PageParam pageParam, Long taskId, Long deviceId);
}
