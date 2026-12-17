package com.eraimp.auth.controller;

import com.eraimp.auth.dto.LoginRequest;
import com.eraimp.auth.dto.LoginResponse;
import com.eraimp.auth.service.AuthService;
import com.eraimp.common.result.R;

import javax.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

  private final AuthService authService;

  /**
   * 用户登录
   *
   * @param request 登录请求
   * @return 登录响应
   */
  @PostMapping("/login")
  public R<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
    LoginResponse response = authService.login(request);
    return R.ok(response);
  }
}
