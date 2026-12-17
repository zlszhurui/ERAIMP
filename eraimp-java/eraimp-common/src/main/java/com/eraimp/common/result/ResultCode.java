package com.eraimp.common.result;

/**
 * 系统状态码常量
 */
public final class ResultCode {

  private ResultCode() {
  }

  /** 成功 */
  public static final int SUCCESS = 200;

  /** 请求参数错误 */
  public static final int BAD_REQUEST = 400;

  /** 未认证 */
  public static final int UNAUTHORIZED = 401;

  /** 无权限 */
  public static final int FORBIDDEN = 403;

  /** 资源不存在 */
  public static final int NOT_FOUND = 404;

  /** 服务器内部错误 */
  public static final int INTERNAL_ERROR = 500;
}
