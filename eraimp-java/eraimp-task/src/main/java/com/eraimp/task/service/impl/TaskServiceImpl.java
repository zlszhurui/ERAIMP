package com.eraimp.task.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.eraimp.common.exception.BusinessException;
import com.eraimp.common.result.PageResult;
import com.eraimp.task.convert.TaskConvert;
import com.eraimp.task.dto.SimulationRequestDTO;
import com.eraimp.task.dto.SimulationResultDTO;
import com.eraimp.task.dto.TaskDefinitionDTO;
import com.eraimp.task.dto.TaskQueryDTO;
import com.eraimp.task.entity.SimulationRecord;
import com.eraimp.task.entity.TaskDefinition;
import com.eraimp.task.mapper.SimulationRecordMapper;
import com.eraimp.task.mapper.TaskDefinitionMapper;
import com.eraimp.task.service.TaskService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 任务编排与仿真服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

  private final TaskDefinitionMapper taskDefinitionMapper;
  private final SimulationRecordMapper simulationRecordMapper;
  private final TaskConvert taskConvert;
  private final ObjectMapper objectMapper = new ObjectMapper();

  @Override
  public PageResult<TaskDefinitionDTO> pageTasks(TaskQueryDTO queryDTO) {
    Page<TaskDefinition> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

    LambdaQueryWrapper<TaskDefinition> wrapper = new LambdaQueryWrapper<>();
    wrapper.like(StringUtils.hasText(queryDTO.getTaskName()),
            TaskDefinition::getTaskName, queryDTO.getTaskName())
        .eq(StringUtils.hasText(queryDTO.getTaskType()),
            TaskDefinition::getTaskType, queryDTO.getTaskType())
        .eq(StringUtils.hasText(queryDTO.getStatus()),
            TaskDefinition::getStatus, queryDTO.getStatus())
        .orderByDesc(TaskDefinition::getCreatedAt);

    IPage<TaskDefinition> taskPage = taskDefinitionMapper.selectPage(page, wrapper);

    List<TaskDefinitionDTO> dtoList = taskPage.getRecords().stream()
        .map(taskConvert::toDTO)
        .collect(Collectors.toList());

    return new PageResult<>(dtoList, taskPage.getTotal());
  }

  @Override
  public TaskDefinitionDTO getTaskById(Long id) {
    TaskDefinition task = taskDefinitionMapper.selectById(id);
    if (task == null) {
      throw new BusinessException(404, "任务不存在: " + id);
    }
    return taskConvert.toDTO(task);
  }

  @Override
  public TaskDefinitionDTO createTask(TaskDefinition task) {
    // 任务编码为空时自动生成（TSK-yyyyMMdd-序号）
    if (!StringUtils.hasText(task.getTaskCode())) {
      task.setTaskCode(generateTaskCode());
    }

    // 检查任务编码是否重复
    LambdaQueryWrapper<TaskDefinition> checkWrapper = new LambdaQueryWrapper<>();
    checkWrapper.eq(TaskDefinition::getTaskCode, task.getTaskCode());
    Long count = taskDefinitionMapper.selectCount(checkWrapper);
    if (count > 0) {
      throw new BusinessException(400, "任务编码已存在: " + task.getTaskCode());
    }

    // DAG校验
    validateDag(task.getDagJson());

    // 设置默认值
    if (task.getStatus() == null) {
      task.setStatus("draft");
    }
    if (task.getPriority() == null) {
      task.setPriority(0);
    }

    taskDefinitionMapper.insert(task);
    log.info("创建任务成功: taskCode={}", task.getTaskCode());

    return taskConvert.toDTO(task);
  }

  /**
   * 生成任务编码：TSK-yyyyMMdd-序号（序号 = 当天已有 TSK 前缀任务数 + 1）
   */
  private String generateTaskCode() {
    String date = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
    LambdaQueryWrapper<TaskDefinition> wrapper = new LambdaQueryWrapper<>();
    wrapper.likeRight(TaskDefinition::getTaskCode, "TSK-" + date + "-");
    Long count = taskDefinitionMapper.selectCount(wrapper);
    return "TSK-" + date + "-" + String.format("%03d", (count == null ? 0 : count) + 1);
  }

  @Override
  public TaskDefinitionDTO updateTask(Long id, TaskDefinition task) {
    TaskDefinition existing = taskDefinitionMapper.selectById(id);
    if (existing == null) {
      throw new BusinessException(404, "任务不存在: " + id);
    }

    // 如果修改了DAG，需要重新校验
    if (StringUtils.hasText(task.getDagJson())) {
      validateDag(task.getDagJson());
    }

    task.setId(id);
    taskDefinitionMapper.updateById(task);
    log.info("更新任务成功: id={}", id);

    TaskDefinition updated = taskDefinitionMapper.selectById(id);
    return taskConvert.toDTO(updated);
  }

  @Override
  public void deleteTask(Long id) {
    TaskDefinition existing = taskDefinitionMapper.selectById(id);
    if (existing == null) {
      throw new BusinessException(404, "任务不存在: " + id);
    }

    taskDefinitionMapper.deleteById(id);
    log.info("删除任务成功: id={}", id);
  }

  @Override
  public TaskDefinitionDTO publishTask(Long id) {
    TaskDefinition task = taskDefinitionMapper.selectById(id);
    if (task == null) {
      throw new BusinessException(404, "任务不存在: " + id);
    }

    // 发布前校验DAG
    validateDag(task.getDagJson());

    task.setStatus("published");
    taskDefinitionMapper.updateById(task);
    log.info("发布任务成功: id={}", id);

    return taskConvert.toDTO(task);
  }

  @Override
  public TaskDefinitionDTO startTask(Long id) {
    TaskDefinition task = taskDefinitionMapper.selectById(id);
    if (task == null) {
      throw new BusinessException(404, "任务不存在: " + id);
    }

    // 仅草稿/已发布状态可手动启动
    String status = task.getStatus();
    if (!"draft".equals(status) && !"published".equals(status)) {
      throw new BusinessException(400, "当前状态[" + status + "]的任务不能手动启动，仅草稿/已发布状态可启动");
    }

    // 启动前校验DAG
    validateDag(task.getDagJson());

    task.setStatus("running");
    taskDefinitionMapper.updateById(task);
    log.info("手动启动任务成功: id={}, taskCode={}", id, task.getTaskCode());

    return taskConvert.toDTO(task);
  }

  @Override
  public TaskDefinitionDTO pauseTask(Long id) {
    TaskDefinition task = taskDefinitionMapper.selectById(id);
    if (task == null) {
      throw new BusinessException(404, "任务不存在: " + id);
    }
    if (!"running".equals(task.getStatus())) {
      throw new BusinessException(400, "当前状态[" + task.getStatus() + "]的任务不能暂停，仅执行中状态可暂停");
    }
    task.setStatus("paused");
    taskDefinitionMapper.updateById(task);
    log.info("暂停任务成功: id={}, taskCode={}", id, task.getTaskCode());
    return taskConvert.toDTO(task);
  }

  @Override
  public TaskDefinitionDTO resumeTask(Long id) {
    TaskDefinition task = taskDefinitionMapper.selectById(id);
    if (task == null) {
      throw new BusinessException(404, "任务不存在: " + id);
    }
    if (!"paused".equals(task.getStatus())) {
      throw new BusinessException(400, "当前状态[" + task.getStatus() + "]的任务不能继续，仅已暂停状态可继续");
    }
    task.setStatus("running");
    taskDefinitionMapper.updateById(task);
    log.info("继续任务成功: id={}, taskCode={}", id, task.getTaskCode());
    return taskConvert.toDTO(task);
  }

  @Override
  public SimulationResultDTO simulate(SimulationRequestDTO requestDTO) {
    TaskDefinition task = taskDefinitionMapper.selectById(requestDTO.getTaskDefinitionId());
    if (task == null) {
      throw new BusinessException(404, "任务定义不存在: " + requestDTO.getTaskDefinitionId());
    }

    // 解析DAG并计算路径
    SimulationResultDTO result = calculatePath(task.getDagJson(),
        requestDTO.getStartNodeId(), requestDTO.getEndNodeId());

    result.setTaskDefinitionId(requestDTO.getTaskDefinitionId());
    result.setStatus("completed");

    // 保存仿真记录
    SimulationRecord record = new SimulationRecord();
    record.setTaskDefinitionId(requestDTO.getTaskDefinitionId());
    record.setStartNodeId(requestDTO.getStartNodeId());
    record.setEndNodeId(requestDTO.getEndNodeId());
    try {
      record.setPathJson(objectMapper.writeValueAsString(result.getPath()));
    } catch (Exception e) {
      record.setPathJson("[]");
    }
    record.setTotalDistance(result.getTotalDistance());
    record.setTotalTime(result.getTotalTime());
    record.setTotalPower(result.getTotalPower());
    record.setStatus("completed");

    simulationRecordMapper.insert(record);
    result.setId(record.getId());

    log.info("仿真推演完成: simulationId={}, distance={}, time={}, power={}",
        record.getId(), result.getTotalDistance(), result.getTotalTime(), result.getTotalPower());

    return result;
  }

  @Override
  public SimulationResultDTO getSimulationResult(Long id) {
    SimulationRecord record = simulationRecordMapper.selectById(id);
    if (record == null) {
      throw new BusinessException(404, "仿真记录不存在: " + id);
    }

    SimulationResultDTO result = new SimulationResultDTO();
    result.setId(record.getId());
    result.setTaskDefinitionId(record.getTaskDefinitionId());
    result.setTotalDistance(record.getTotalDistance());
    result.setTotalTime(record.getTotalTime());
    result.setTotalPower(record.getTotalPower());
    result.setStatus(record.getStatus());

    // 解析路径
    if (StringUtils.hasText(record.getPathJson())) {
      try {
        List<String> path = objectMapper.readValue(record.getPathJson(),
            objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
        result.setPath(path);
      } catch (Exception e) {
        result.setPath(new ArrayList<>());
      }
    } else {
      result.setPath(new ArrayList<>());
    }

    return result;
  }

  // ==================== DAG 校验 ====================

  /**
   * DAG校验：拓扑排序检测无环 + 必填参数检查
   *
   * @param dagJson DAG的JSON字符串
   */
  @SuppressWarnings("unchecked")
  private void validateDag(String dagJson) {
    if (!StringUtils.hasText(dagJson)) {
      throw new BusinessException(400, "DAG定义不能为空");
    }

    Map<String, Object> dag;
    try {
      dag = objectMapper.readValue(dagJson, Map.class);
    } catch (Exception e) {
      throw new BusinessException(400, "DAG定义JSON格式错误: " + e.getMessage());
    }

    List<Map<String, Object>> nodes = (List<Map<String, Object>>) dag.get("nodes");
    List<Map<String, Object>> edges = (List<Map<String, Object>>) dag.get("edges");

    if (nodes == null || nodes.isEmpty()) {
      throw new BusinessException(400, "DAG节点不能为空");
    }
    if (edges == null) {
      edges = new ArrayList<>();
    }

    // 必填参数检查：每个节点必须有id和name
    Set<String> nodeIds = new HashSet<>();
    for (Map<String, Object> node : nodes) {
      String nodeId = (String) node.get("id");
      if (!StringUtils.hasText(nodeId)) {
        throw new BusinessException(400, "DAG节点缺少id字段");
      }
      String nodeName = (String) node.get("name");
      if (!StringUtils.hasText(nodeName)) {
        throw new BusinessException(400, "DAG节点[" + nodeId + "]缺少name字段");
      }
      if (!nodeIds.add(nodeId)) {
        throw new BusinessException(400, "DAG节点ID重复: " + nodeId);
      }
    }

    // 构建邻接表和入度表
    Map<String, List<String>> adjacency = new HashMap<>();
    Map<String, Integer> inDegree = new HashMap<>();
    for (String nodeId : nodeIds) {
      adjacency.put(nodeId, new ArrayList<>());
      inDegree.put(nodeId, 0);
    }

    for (Map<String, Object> edge : edges) {
      String from = (String) edge.get("from");
      String to = (String) edge.get("to");
      if (!StringUtils.hasText(from) || !StringUtils.hasText(to)) {
        throw new BusinessException(400, "DAG边缺少from或to字段");
      }
      if (!nodeIds.contains(from)) {
        throw new BusinessException(400, "DAG边引用了不存在的节点: " + from);
      }
      if (!nodeIds.contains(to)) {
        throw new BusinessException(400, "DAG边引用了不存在的节点: " + to);
      }
      adjacency.get(from).add(to);
      inDegree.put(to, inDegree.get(to) + 1);
    }

    // 拓扑排序（Kahn算法）检测环
    Queue<String> queue = new LinkedList<>();
    for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
      if (entry.getValue() == 0) {
        queue.add(entry.getKey());
      }
    }

    int processedCount = 0;
    while (!queue.isEmpty()) {
      String current = queue.poll();
      processedCount++;
      for (String neighbor : adjacency.get(current)) {
        int newDegree = inDegree.get(neighbor) - 1;
        inDegree.put(neighbor, newDegree);
        if (newDegree == 0) {
          queue.add(neighbor);
        }
      }
    }

    if (processedCount != nodeIds.size()) {
      throw new BusinessException(400, "DAG存在环，无法进行拓扑排序");
    }

    log.info("DAG校验通过: nodes={}, edges={}", nodes.size(), edges.size());
  }

  // ==================== 仿真推演 ====================

  /**
   * 计算路径距离/时间/功耗
   *
   * @param dagJson    DAG的JSON字符串
   * @param startNodeId 起始节点
   * @param endNodeId   结束节点
   * @return 仿真结果
   */
  @SuppressWarnings("unchecked")
  private SimulationResultDTO calculatePath(String dagJson, String startNodeId, String endNodeId) {
    Map<String, Object> dag;
    try {
      dag = objectMapper.readValue(dagJson, Map.class);
    } catch (Exception e) {
      throw new BusinessException(400, "DAG定义JSON格式错误: " + e.getMessage());
    }

    List<Map<String, Object>> nodes = (List<Map<String, Object>>) dag.get("nodes");
    List<Map<String, Object>> edges = (List<Map<String, Object>>) dag.get("edges");

    if (nodes == null || nodes.isEmpty()) {
      throw new BusinessException(400, "DAG节点为空");
    }
    if (edges == null) {
      edges = new ArrayList<>();
    }

    Set<String> nodeIds = new HashSet<>();
    for (Map<String, Object> node : nodes) {
      nodeIds.add((String) node.get("id"));
    }

    if (!nodeIds.contains(startNodeId)) {
      throw new BusinessException(400, "起始节点不存在: " + startNodeId);
    }
    if (!nodeIds.contains(endNodeId)) {
      throw new BusinessException(400, "结束节点不存在: " + endNodeId);
    }

    // 构建邻接表（带距离/时间/功耗信息）
    Map<String, List<Map<String, Object>>> adjacency = new HashMap<>();
    for (String nodeId : nodeIds) {
      adjacency.put(nodeId, new ArrayList<>());
    }
    for (Map<String, Object> edge : edges) {
      String from = (String) edge.get("from");
      adjacency.get(from).add(edge);
    }

    // 使用DFS查找从start到end的路径
    List<String> path = new ArrayList<>();
    Set<String> visited = new HashSet<>();
    boolean found = dfsFindPath(adjacency, startNodeId, endNodeId, path, visited);

    if (!found) {
      throw new BusinessException(400, "无法找到从[" + startNodeId + "]到[" + endNodeId + "]的路径");
    }

    // 计算路径上的总距离/时间/功耗
    BigDecimal totalDistance = BigDecimal.ZERO;
    BigDecimal totalTime = BigDecimal.ZERO;
    BigDecimal totalPower = BigDecimal.ZERO;

    for (int i = 0; i < path.size() - 1; i++) {
      String from = path.get(i);
      String to = path.get(i + 1);
      // 找到from->to的边
      for (Map<String, Object> edge : adjacency.get(from)) {
        if (to.equals(edge.get("to"))) {
          totalDistance = totalDistance.add(toBigDecimal(edge.get("distance")));
          totalTime = totalTime.add(toBigDecimal(edge.get("time")));
          totalPower = totalPower.add(toBigDecimal(edge.get("power")));
          break;
        }
      }
    }

    SimulationResultDTO result = new SimulationResultDTO();
    result.setPath(path);
    result.setTotalDistance(totalDistance);
    result.setTotalTime(totalTime);
    result.setTotalPower(totalPower);

    return result;
  }

  /**
   * DFS查找路径
   */
  private boolean dfsFindPath(Map<String, List<Map<String, Object>>> adjacency,
                              String current, String target,
                              List<String> path, Set<String> visited) {
    path.add(current);
    visited.add(current);

    if (current.equals(target)) {
      return true;
    }

    for (Map<String, Object> edge : adjacency.get(current)) {
      String next = (String) edge.get("to");
      if (!visited.contains(next)) {
        if (dfsFindPath(adjacency, next, target, path, visited)) {
          return true;
        }
      }
    }

    path.remove(path.size() - 1);
    return false;
  }

  /**
   * 将Object转为BigDecimal
   */
  private BigDecimal toBigDecimal(Object value) {
    if (value == null) {
      return BigDecimal.ZERO;
    }
    if (value instanceof BigDecimal) {
      return (BigDecimal) value;
    }
    if (value instanceof Number) {
      return new BigDecimal(value.toString());
    }
    try {
      return new BigDecimal(value.toString());
    } catch (NumberFormatException e) {
      return BigDecimal.ZERO;
    }
  }
}
