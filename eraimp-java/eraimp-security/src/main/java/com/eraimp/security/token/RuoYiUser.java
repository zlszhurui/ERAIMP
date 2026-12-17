package com.eraimp.security.token;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

/**
 * 从若依令牌中还原出来的登录用户身份。
 */
@Data
public class RuoYiUser {

  /** 若依在线会话标识 */
  private String sessionId;

  /** 用户 ID */
  private Long userId;

  /** 部门 ID */
  private Long deptId;

  /** 登录账号 */
  private String username;

  /** 是否超级管理员 */
  private boolean admin;

  /** 角色标识列表 */
  private List<String> roles = new ArrayList<>();

  /** 权限标识列表 */
  private List<String> permissions = new ArrayList<>();

  /**
   * 用于透传给下游的 X-Roles 请求头值。
   */
  public String roleHeaderValue() {
    return String.join(",", roles);
  }
}
