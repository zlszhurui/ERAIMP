package com.eraimp.security;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 若依统一鉴权相关的公共常量。
 */
public final class RuoYiSecurityConstants {

  /** 下游服务读取用户 ID 的请求头 */
  public static final String HEADER_USER_ID = "X-User-Id";

  /** 下游服务读取用户名的请求头 */
  public static final String HEADER_USERNAME = "X-Username";

  /** 下游服务读取部门 ID 的请求头 */
  public static final String HEADER_DEPT_ID = "X-Dept-Id";

  /** 下游服务读取是否超级管理员的请求头 */
  public static final String HEADER_ADMIN = "X-Admin";

  /** 下游服务读取角色标识（逗号分隔）的请求头 */
  public static final String HEADER_ROLES = "X-Roles";

  /** 身份请求头集合，网关转发前必须剔除客户端自带的同名头，防止伪造 */
  public static final List<String> IDENTITY_HEADERS = Collections.unmodifiableList(Arrays.asList(
      HEADER_USER_ID, HEADER_USERNAME, HEADER_DEPT_ID, HEADER_ADMIN, HEADER_ROLES));

  private RuoYiSecurityConstants() {
  }
}
