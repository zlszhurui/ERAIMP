package com.eraimp.task.service;

import com.eraimp.common.result.PageResult;
import com.eraimp.task.dto.SimulationRequestDTO;
import com.eraimp.task.dto.SimulationResultDTO;
import com.eraimp.task.dto.TaskDefinitionDTO;
import com.eraimp.task.dto.TaskQueryDTO;
import com.eraimp.task.entity.TaskDefinition;

/**
 * 任务编排与仿真服务接口
 */
public interface TaskService {

  /**
   * 分页查询任务列表
   *
   * @param queryDTO 查询参数
   * @return 分页结果
   */
  PageResult<TaskDefinitionDTO> pageTasks(TaskQueryDTO queryDTO);

  /**
   * 根据ID查询任务详情
   *
   * @param id 任务ID
   * @return 任务DTO
   */
  TaskDefinitionDTO getTaskById(Long id);

  /**
   * 创建任务（包含DAG校验）
   *
   * @param task 任务定义
   * @return 任务DTO
   */
  TaskDefinitionDTO createTask(TaskDefinition task);

  /**
   * 更新任务
   *
   * @param id   任务ID
   * @param task 任务定义
   * @return 任务DTO
   */
  TaskDefinitionDTO updateTask(Long id, TaskDefinition task);

  /**
   * 删除任务（逻辑删除）
   *
   * @param id 任务ID
   */
  void deleteTask(Long id);

  /**
   * 发布任务
   *
   * @param id 任务ID
   * @return 任务DTO
   */
  TaskDefinitionDTO publishTask(Long id);

  /**
   * 手动启动任务（用于手动触发类任务，如导览/接待等按需场景）
   *
   * @param id 任务ID
   * @return 任务DTO
   */
  TaskDefinitionDTO startTask(Long id);

  /**
   * 暂停执行中的任务
   *
   * @param id 任务ID
   * @return 任务DTO
   */
  TaskDefinitionDTO pauseTask(Long id);

  /**
   * 继续执行已暂停的任务
   *
   * @param id 任务ID
   * @return 任务DTO
   */
  TaskDefinitionDTO resumeTask(Long id);

  /**
   * 发起仿真推演
   *
   * @param requestDTO 仿真请求
   * @return 仿真结果
   */
  SimulationResultDTO simulate(SimulationRequestDTO requestDTO);

  /**
   * 查询仿真结果
   *
   * @param id 仿真记录ID
   * @return 仿真结果
   */
  SimulationResultDTO getSimulationResult(Long id);
}
