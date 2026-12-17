package com.eraimp.scheduling.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import lombok.Data;

/**
 * 调度请求DTO
 */
@Data
public class SchedulingRequestDTO implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 任务ID */
  @NotNull(message = "任务ID不能为空")
  private Long taskId;

  /** 候选设备ID列表 */
  @NotEmpty(message = "候选设备列表不能为空")
  private List<Long> candidateDeviceIds;

  /** 任务优先级 */
  private Integer taskPriority;

  /** 所需负载 */
  private BigDecimal requiredLoad;
}
