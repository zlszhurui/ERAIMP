package com.eraimp.common.exception;

/**
 * 业务异常类
 */
public class BusinessException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  /** 错误码 */
  private final int code;

  /**
   * 构造业务异常（默认500）
   *
   * @param msg 错误信息
   */
  public BusinessException(String msg) {
    super(msg);
    this.code = 500;
  }

  /**
   * 构造业务异常
   *
   * @param code 错误码
   * @param msg  错误信息
   */
  public BusinessException(int code, String msg) {
    super(msg);
    this.code = code;
  }

  public int getCode() {
    return code;
  }
}
