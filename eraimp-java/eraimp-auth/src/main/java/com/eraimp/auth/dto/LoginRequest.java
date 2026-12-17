package com.eraimp.auth.dto;

import java.io.Serializable;

import javax.validation.constraints.NotBlank;

import lombok.Data;

/**
 * 登录请求DTO
 */
@Data
public class LoginRequest implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 用户名 */
  @NotBlank(message = "用户名不能为空")
  private String username;

  /** 密码 */
  @NotBlank(message = "密码不能为空")
  private String password;
}
