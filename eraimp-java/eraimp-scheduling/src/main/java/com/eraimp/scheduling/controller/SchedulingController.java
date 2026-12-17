package com.eraimp.scheduling.controller;

import java.util.List;

import javax.validation.Valid;

import com.eraimp.common.base.PageParam;
import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.scheduling.dto.DeviceScoreDTO;
import com.eraimp.scheduling.dto.SchedulingRequestDTO;
import com.eraimp.scheduling.dto.WeightConfigDTO;
import com.eraimp.scheduling.entity.SchedulingRecord;
import com.eraimp.scheduling.service.SchedulingService;

import lombok.RequiredArgsConstructor;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 调度控制器
 */
@RestController
@RequestMapping("/api/v1/scheduling")
@RequiredArgsConstructor
@Validated
public class SchedulingController {

  private final SchedulingService schedulingService;

  /**
   * 候选设备评分
   */
  @PostMapping("/candidates")
  public R<List<DeviceScoreDTO>> scoreCandidates(@Valid @RequestBody SchedulingRequestDTO requestDTO) {
    List<DeviceScoreDTO> results = schedulingService.scoreCandidates(requestDTO);
    return R.ok(results);
  }

  /**
   * 获取权重配置列表
   */
  @GetMapping("/weights")
  public R<List<WeightConfigDTO>> getWeightConfigs() {
    List<WeightConfigDTO> configs = schedulingService.getWeightConfigs();
    return R.ok(configs);
  }

  /**
   * 更新权重配置
   */
  @PutMapping("/weights/{id}")
  public R<WeightConfigDTO> updateWeight(@PathVariable Long id, @RequestBody WeightConfigDTO dto) {
    WeightConfigDTO result = schedulingService.updateWeight(id, dto);
    return R.ok(result);
  }

  /**
   * 分页查询调度记录（支持 taskId / deviceId 筛选，回填设备与任务信息）
   */
  @GetMapping("/records")
  public R<PageResult<SchedulingRecord>> pageRecords(PageParam pageParam,
      @RequestParam(required = false) Long taskId,
      @RequestParam(required = false) Long deviceId) {
    PageResult<SchedulingRecord> result = schedulingService.pageRecords(pageParam, taskId, deviceId);
    return R.ok(result);
  }
}
