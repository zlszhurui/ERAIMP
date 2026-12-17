package com.eraimp.common.result;

import java.io.Serializable;
import java.util.List;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.Data;

/**
 * 分页结果包装类
 *
 * @param <T> 数据类型
 */
@Data
public class PageResult<T> implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 数据列表 */
  private List<T> rows;

  /** 总记录数 */
  private long total;

  public PageResult() {
  }

  public PageResult(List<T> rows, long total) {
    this.rows = rows;
    this.total = total;
  }

  /**
   * 从 MyBatis Plus Page 构建分页结果
   */
  public static <T> PageResult<T> of(Page<T> page) {
    return new PageResult<>(page.getRecords(), page.getTotal());
  }
}
