package com.eraimp.map.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 任务编排-路线节点（biz_route_node） */
@Data
@TableName("biz_route_node")
public class OrchestrateRouteNode {

  @TableId(type = IdType.AUTO)
  private Long id;

  private Long routeId;
  private Integer sortNum;
  private Long navId;
  private String arrivalAction;
  private Long waitMs;
}
