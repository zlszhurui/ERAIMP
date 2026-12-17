package com.eraimp.common.base;

import java.io.Serializable;

import lombok.Data;

/**
 * 分页查询参数基类
 */
@Data
public class PageParam implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 当前页码（默认1） */
  private Integer pageNum = 1;

  /** 每页条数（默认10） */
  private Integer pageSize = 10;
}
