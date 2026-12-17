package com.eraimp.auth.service.impl;

import java.util.Date;

import javax.crypto.SecretKey;

import com.eraimp.auth.dto.LoginRequest;
import com.eraimp.auth.dto.LoginResponse;
import com.eraimp.auth.entity.SysUser;
import com.eraimp.auth.mapper.SysUserMapper;
import com.eraimp.auth.service.AuthService;
import com.eraimp.common.exception.BusinessException;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 认证服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

  private final SysUserMapper sysUserMapper;

  /** JWT密钥（从配置文件读取） */
  @Value("${eraimp.jwt.secret:eraimp-secret-key-for-jwt-token-generation-2024}")
  private String jwtSecret;

  /** JWT过期时间（毫秒），默认24小时 */
  @Value("${eraimp.jwt.expiration:86400000}")
  private long jwtExpiration;

  @Override
  public LoginResponse login(LoginRequest request) {
    // 根据用户名查询用户
    SysUser user = sysUserMapper.selectUserByUsername(request.getUsername());
    if (user == null) {
      log.warn("用户不存在: {}", request.getUsername());
      throw new BusinessException(401, "用户名或密码错误");
    }

    // 检查用户状态
    if (user.getStatus() != null && user.getStatus() == 0) {
      log.warn("用户已被禁用: {}", request.getUsername());
      throw new BusinessException(403, "账号已被禁用，请联系管理员");
    }

    // 密码校验（简化实现：直接比较明文，后续替换为BCrypt）
    if (!request.getPassword().equals(user.getPassword())) {
      log.warn("密码错误: {}", request.getUsername());
      throw new BusinessException(401, "用户名或密码错误");
    }

    // 生成JWT令牌
    String token = generateToken(user);

    // 构建响应
    LoginResponse response = new LoginResponse();
    response.setToken(token);

    LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
    userInfo.setId(user.getId());
    userInfo.setUsername(user.getUsername());
    userInfo.setNickname(user.getNickname());
    userInfo.setEmail(user.getEmail());
    userInfo.setPhone(user.getPhone());
    userInfo.setDeptId(user.getDeptId());
    response.setUserInfo(userInfo);

    log.info("用户登录成功: {}", request.getUsername());
    return response;
  }

  /**
   * 生成JWT令牌
   *
   * @param user 用户信息
   * @return JWT令牌
   */
  private String generateToken(SysUser user) {
    SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
    Date now = new Date();
    Date expiration = new Date(now.getTime() + jwtExpiration);

    return Jwts.builder()
        .setSubject(user.getUsername())
        .claim("userId", user.getId())
        .claim("username", user.getUsername())
        .setIssuedAt(now)
        .setExpiration(expiration)
        .signWith(key, SignatureAlgorithm.HS256)
        .compact();
  }
}
