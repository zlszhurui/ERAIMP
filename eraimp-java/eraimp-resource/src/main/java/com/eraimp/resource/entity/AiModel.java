package com.eraimp.resource.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** AI 巡检模型配置（biz_ai_model） */
@Data
@TableName("biz_ai_model")
public class AiModel {

  @TableId(type = IdType.AUTO)
  private Long modelId;

  private String modelName;
  private String endpoint;
  /** 适用场景JSON数组 */
  private String scenes;
  /** online/offline */
  private String status;
  private Integer todayCalls;
  private Integer avgMs;
  private String remark;
}
