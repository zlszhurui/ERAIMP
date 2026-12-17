package com.eraimp.task.controller;

import javax.validation.Valid;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.task.dto.SimulationRequestDTO;
import com.eraimp.task.dto.SimulationResultDTO;
import com.eraimp.task.dto.TaskDefinitionDTO;
import com.eraimp.task.dto.TaskQueryDTO;
import com.eraimp.task.entity.TaskDefinition;
import com.eraimp.task.service.TaskService;

import lombok.RequiredArgsConstructor;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 任务编排与仿真控制器
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Validated
public class TaskController {

  private final TaskService taskService;

  // ==================== 任务定义 ====================

  /**
   * 分页查询任务列表
   */
  @GetMapping("/tasks")
  public R<PageResult<TaskDefinitionDTO>> pageTasks(TaskQueryDTO queryDTO) {
    PageResult<TaskDefinitionDTO> result = taskService.pageTasks(queryDTO);
    return R.ok(result);
  }

  /**
   * 查询任务详情
   */
  @GetMapping("/tasks/{id}")
  public R<TaskDefinitionDTO> getTaskById(@PathVariable Long id) {
    TaskDefinitionDTO dto = taskService.getTaskById(id);
    return R.ok(dto);
  }

  /**
   * 创建任务
   */
  @PostMapping("/tasks")
  public R<TaskDefinitionDTO> createTask(@RequestBody TaskDefinition task) {
    TaskDefinitionDTO dto = taskService.createTask(task);
    return R.ok(dto);
  }

  /**
   * 更新任务
   */
  @PutMapping("/tasks/{id}")
  public R<TaskDefinitionDTO> updateTask(@PathVariable Long id, @RequestBody TaskDefinition task) {
    TaskDefinitionDTO dto = taskService.updateTask(id, task);
    return R.ok(dto);
  }

  /**
   * 删除任务
   */
  @DeleteMapping("/tasks/{id}")
  public R<Void> deleteTask(@PathVariable Long id) {
    taskService.deleteTask(id);
    return R.ok();
  }

  /**
   * 发布任务
   */
  @PostMapping("/tasks/{id}/publish")
  public R<TaskDefinitionDTO> publishTask(@PathVariable Long id) {
    TaskDefinitionDTO dto = taskService.publishTask(id);
    return R.ok(dto);
  }

  /**
   * 手动启动任务（手动触发类任务：导览/接待等按需场景，由人工一键启动）
   */
  @PostMapping("/tasks/{id}/start")
  public R<TaskDefinitionDTO> startTask(@PathVariable Long id) {
    TaskDefinitionDTO dto = taskService.startTask(id);
    return R.ok(dto);
  }

  /**
   * 暂停执行中的任务
   */
  @PostMapping("/tasks/{id}/pause")
  public R<TaskDefinitionDTO> pauseTask(@PathVariable Long id) {
    TaskDefinitionDTO dto = taskService.pauseTask(id);
    return R.ok(dto);
  }

  /**
   * 继续执行已暂停的任务
   */
  @PostMapping("/tasks/{id}/resume")
  public R<TaskDefinitionDTO> resumeTask(@PathVariable Long id) {
    TaskDefinitionDTO dto = taskService.resumeTask(id);
    return R.ok(dto);
  }

  // ==================== 仿真推演 ====================

  /**
   * 发起仿真
   */
  @PostMapping("/simulations")
  public R<SimulationResultDTO> simulate(@Valid @RequestBody SimulationRequestDTO requestDTO) {
    SimulationResultDTO result = taskService.simulate(requestDTO);
    return R.ok(result);
  }

  /**
   * 查询仿真结果
   */
  @GetMapping("/simulations/{id}")
  public R<SimulationResultDTO> getSimulationResult(@PathVariable Long id) {
    SimulationResultDTO result = taskService.getSimulationResult(id);
    return R.ok(result);
  }
}
