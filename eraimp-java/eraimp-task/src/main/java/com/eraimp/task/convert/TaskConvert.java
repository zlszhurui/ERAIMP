package com.eraimp.task.convert;

import org.mapstruct.Mapper;

import com.eraimp.task.dto.TaskDefinitionDTO;
import com.eraimp.task.entity.TaskDefinition;

/**
 * 任务对象转换器
 */
@Mapper(componentModel = "spring")
public interface TaskConvert {

  /**
   * 实体转DTO
   *
   * @param task 任务定义实体
   * @return 任务定义DTO
   */
  TaskDefinitionDTO toDTO(TaskDefinition task);
}
