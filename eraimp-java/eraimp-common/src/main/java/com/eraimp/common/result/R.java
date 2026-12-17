package com.eraimp.common.result;

import java.io.Serializable;

import lombok.Data;

/**
 * 统一响应结果包装类
 *
 * @param <T> 数据类型
 */
@Data
public class R<T> implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 状态码 */
  private int code;

  /** 提示信息 */
  private String msg;

  /** 响应数据 */
  private T data;

  public R() {
  }

  public R(int code, String msg, T data) {
    this.code = code;
    this.msg = msg;
    this.data = data;
  }

  /**
   * 成功响应（无数据）
   */
  public static <T> R<T> ok() {
    return new R<>(ResultCode.SUCCESS, "操作成功", null);
  }

  /**
   * 成功响应（带数据）
   */
  public static <T> R<T> ok(T data) {
    return new R<>(ResultCode.SUCCESS, "操作成功", data);
  }

  /**
   * 失败响应
   */
  public static <T> R<T> fail(int code, String msg) {
    return new R<>(code, msg, null);
  }

  /**
   * 失败响应（默认500）
   */
  public static <T> R<T> fail(String msg) {
    return new R<>(ResultCode.INTERNAL_ERROR, msg, null);
  }
}
