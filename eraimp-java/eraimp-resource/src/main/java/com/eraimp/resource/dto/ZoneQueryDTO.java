package com.eraimp.resource.dto;

import com.eraimp.common.base.PageParam;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资源查询DTO（路径/禁行区域共用）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ZoneQueryDTO extends PageParam {

  private static final long serialVersionUID = 1L;

  /** 名称（模糊查询） */
  private String name;

  /** 类型 */
  private String type;

  /** 状态 */
  private String status;
}
