package com.eraimp.scheduling.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.eraimp.common.base.PageParam;
import com.eraimp.common.exception.BusinessException;
import com.eraimp.common.result.PageResult;
import com.eraimp.scheduling.convert.SchedulingConvert;
import com.eraimp.scheduling.dto.DeviceScoreDTO;
import com.eraimp.scheduling.dto.SchedulingRequestDTO;
import com.eraimp.scheduling.dto.WeightConfigDTO;
import com.eraimp.scheduling.entity.SchedulingRecord;
import com.eraimp.scheduling.entity.SchedulingWeight;
import com.eraimp.scheduling.mapper.SchedulingRecordMapper;
import com.eraimp.scheduling.mapper.SchedulingWeightMapper;
import com.eraimp.scheduling.service.SchedulingService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

/**
 * 调度服务实现类（评分算法简化版）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SchedulingServiceImpl implements SchedulingService {

  private final SchedulingWeightMapper schedulingWeightMapper;
  private final SchedulingRecordMapper schedulingRecordMapper;
  private final SchedulingConvert schedulingConvert;

  @Override
  public List<DeviceScoreDTO> scoreCandidates(SchedulingRequestDTO requestDTO) {
    // 获取活跃的权重配置
    Map<String, BigDecimal> weightMap = getActiveWeightMap();

    // 权重默认值（如果数据库中没有配置）
    BigDecimal distanceWeight = weightMap.getOrDefault("distance", new BigDecimal("0.30"));
    BigDecimal batteryWeight = weightMap.getOrDefault("battery", new BigDecimal("0.30"));
    BigDecimal loadWeight = weightMap.getOrDefault("load", new BigDecimal("0.20"));
    BigDecimal priorityWeight = weightMap.getOrDefault("priority", new BigDecimal("0.20"));

    // 对每个候选设备进行评分
    List<DeviceScoreDTO> results = new ArrayList<>();
    for (Long deviceId : requestDTO.getCandidateDeviceIds()) {
      DeviceScoreDTO score = calculateDeviceScore(
          deviceId, requestDTO.getTaskPriority(),
          distanceWeight, batteryWeight, loadWeight, priorityWeight);
      results.add(score);
    }

    // 按评分降序排序
    results.sort(Comparator.comparing(DeviceScoreDTO::getScore).reversed());

    // 设置推荐结果（评分最高的前30%为推荐）
    int recommendCount = Math.max(1, (int) Math.ceil(results.size() * 0.3));
    for (int i = 0; i < results.size(); i++) {
      if (i < recommendCount) {
        results.get(i).setRecommendation("recommended");
      } else {
        results.get(i).setRecommendation("not_recommended");
      }
    }

    // 保存调度记录
    for (DeviceScoreDTO score : results) {
      SchedulingRecord record = new SchedulingRecord();
      record.setTaskId(requestDTO.getTaskId());
      record.setDeviceId(score.getDeviceId());
      // 总评分（入库字段）
      record.setTotalScore(score.getScore());
      // 各维度评分（入库字段）—— priorityScore 无对应列，存入 score_proficiency
      record.setScoreDistance(score.getDistanceScore());
      record.setScoreBattery(score.getBatteryScore());
      record.setScoreLoad(score.getLoadScore());
      record.setScoreProficiency(score.getPriorityScore());
      schedulingRecordMapper.insert(record);
    }

    log.info("候选设备评分完成: taskId={}, candidateCount={}", requestDTO.getTaskId(), results.size());

    return results;
  }

  @Override
  public List<WeightConfigDTO> getWeightConfigs() {
    LambdaQueryWrapper<SchedulingWeight> wrapper = new LambdaQueryWrapper<>();
    wrapper.orderByAsc(SchedulingWeight::getWeightType);

    List<SchedulingWeight> weights = schedulingWeightMapper.selectList(wrapper);

    return weights.stream()
        .map(schedulingConvert::toDTO)
        .collect(Collectors.toList());
  }

  @Override
  public WeightConfigDTO updateWeight(Long id, WeightConfigDTO dto) {
    SchedulingWeight existing = schedulingWeightMapper.selectById(id);
    if (existing == null) {
      throw new BusinessException(404, "权重配置不存在: " + id);
    }

    dto.setId(id);
    SchedulingWeight weight = schedulingConvert.toEntity(dto);
    weight.setId(id);
    schedulingWeightMapper.updateById(weight);
    log.info("更新权重配置成功: id={}", id);

    SchedulingWeight updated = schedulingWeightMapper.selectById(id);
    return schedulingConvert.toDTO(updated);
  }

  @Override
  public PageResult<SchedulingRecord> pageRecords(PageParam pageParam, Long taskId, Long deviceId) {
    Page<SchedulingRecord> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());

    LambdaQueryWrapper<SchedulingRecord> wrapper = new LambdaQueryWrapper<>();
    if (taskId != null) {
      wrapper.eq(SchedulingRecord::getTaskId, taskId);
    }
    if (deviceId != null) {
      wrapper.eq(SchedulingRecord::getDeviceId, deviceId);
    }
    wrapper.orderByDesc(SchedulingRecord::getCreatedAt);

    IPage<SchedulingRecord> recordPage = schedulingRecordMapper.selectPage(page, wrapper);

    // 回填设备编码/名称与任务编号（同库轻量关联查询）
    if (!recordPage.getRecords().isEmpty()) {
      Map<Long, String[]> deviceMap = listDeviceRefs();
      Map<Long, String> taskMap = listTaskCodes();
      recordPage.getRecords().forEach(r -> {
        String[] dev = deviceMap.get(r.getDeviceId());
        if (dev != null) {
          r.setDeviceCode(dev[0]);
          r.setDeviceName(dev[1]);
        }
        String code = taskMap.get(r.getTaskId());
        if (code != null) {
          r.setTaskCode(code);
        }
      });
    }

    return new PageResult<>(recordPage.getRecords(), recordPage.getTotal());
  }

  /** 查询设备编码/名称映射（biz_device 全量，设备规模小） */
  private Map<Long, String[]> listDeviceRefs() {
    Map<Long, String[]> map = new HashMap<>();
    schedulingRecordMapper.selectDeviceRefs().forEach(row -> {
      Long id = ((Number) row.get("id")).longValue();
      map.put(id, new String[] { (String) row.get("device_code"), (String) row.get("device_name") });
    });
    return map;
  }

  /** 查询任务编号映射（task_definition 全量） */
  private Map<Long, String> listTaskCodes() {
    Map<Long, String> map = new HashMap<>();
    schedulingRecordMapper.selectTaskCodes().forEach(row -> {
      Long id = ((Number) row.get("id")).longValue();
      map.put(id, (String) row.get("task_code"));
    });
    return map;
  }

  // ==================== 评分算法（简化版） ====================

  /**
   * 计算单个设备评分
   * 使用基于设备ID的确定性伪随机分数，模拟实际场景
   */
  private DeviceScoreDTO calculateDeviceScore(Long deviceId, Integer taskPriority,
                                              BigDecimal distanceWeight, BigDecimal batteryWeight,
                                              BigDecimal loadWeight, BigDecimal priorityWeight) {
    // 基于设备ID生成确定性的各项分数（0-100，归一化到0-1）
    BigDecimal distanceScore = normalizeScore(((deviceId.hashCode() % 100) + 100) % 100);
    BigDecimal batteryScore = normalizeScore(((deviceId.hashCode() * 7 % 100) + 100) % 100);
    BigDecimal loadScore = normalizeScore(((deviceId.hashCode() * 13 % 100) + 100) % 100);

    // 优先级分数（基于任务优先级）
    BigDecimal priorityScore;
    if (taskPriority != null) {
      priorityScore = normalizeScore((taskPriority % 10) * 10);
    } else {
      priorityScore = normalizeScore(50);
    }

    // 加权总分
    BigDecimal totalScore = distanceScore.multiply(distanceWeight)
        .add(batteryScore.multiply(batteryWeight))
        .add(loadScore.multiply(loadWeight))
        .add(priorityScore.multiply(priorityWeight))
        .setScale(4, RoundingMode.HALF_UP);

    DeviceScoreDTO dto = new DeviceScoreDTO();
    dto.setDeviceId(deviceId);
    dto.setScore(totalScore);
    dto.setDistanceScore(distanceScore);
    dto.setBatteryScore(batteryScore);
    dto.setLoadScore(loadScore);
    dto.setPriorityScore(priorityScore);

    return dto;
  }

  /**
   * 将0-100的分数归一化到0-1
   */
  private BigDecimal normalizeScore(int score) {
    return new BigDecimal(score).divide(new BigDecimal(100), 4, RoundingMode.HALF_UP);
  }

  /**
   * 获取活跃权重配置Map
   */
  private Map<String, BigDecimal> getActiveWeightMap() {
    LambdaQueryWrapper<SchedulingWeight> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(SchedulingWeight::getStatus, "active");

    List<SchedulingWeight> weights = schedulingWeightMapper.selectList(wrapper);

    Map<String, BigDecimal> map = new HashMap<>();
    for (SchedulingWeight weight : weights) {
      if (weight.getWeightValue() != null) {
        map.put(weight.getWeightType(), weight.getWeightValue());
      }
    }

    return map;
  }
}
