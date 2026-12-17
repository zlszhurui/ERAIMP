package com.eraimp.scheduling.convert;

import org.mapstruct.Mapper;

import com.eraimp.scheduling.dto.WeightConfigDTO;
import com.eraimp.scheduling.entity.SchedulingWeight;

/**
 * 调度对象转换器
 */
@Mapper(componentModel = "spring")
public interface SchedulingConvert {

  /**
   * 权重配置实体转DTO
   */
  WeightConfigDTO toDTO(SchedulingWeight weight);

  /**
   * 权重配置DTO转实体
   */
  SchedulingWeight toEntity(WeightConfigDTO dto);
}
