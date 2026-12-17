package com.eraimp.auth.service;

import com.eraimp.auth.dto.LoginRequest;
import com.eraimp.auth.dto.LoginResponse;

/**
 * 认证服务接口
 */
public interface AuthService {

  /**
   * 用户登录
   *
   * @param request 登录请求
   * @return 登录响应（含JWT令牌和用户信息）
   */
  LoginResponse login(LoginRequest request);
}
