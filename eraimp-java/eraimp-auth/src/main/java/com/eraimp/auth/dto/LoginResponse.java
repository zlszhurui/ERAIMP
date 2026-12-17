package com.eraimp.auth.dto;

import java.io.Serializable;

import lombok.Data;

/**
 * 登录响应DTO
 */
@Data
public class LoginResponse implements Serializable {

  private static final long serialVersionUID = 1L;

  /** JWT令牌 */
  private String token;

  /** 用户信息 */
  private UserInfo userInfo;

  /**
   * 用户信息内部类
   */
  @Data
  public static class UserInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** 昵称 */
    private String nickname;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String phone;

    /** 部门ID */
    private Long deptId;
  }
}
