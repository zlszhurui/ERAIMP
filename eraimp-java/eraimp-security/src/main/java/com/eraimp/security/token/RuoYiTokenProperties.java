package com.eraimp.security.token;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * 若依令牌校验配置。
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "eraimp.ruoyi.token")
public class RuoYiTokenProperties {

  /** 与若依后端 token.secret 完全一致，长度不少于 64 字节（HS512 要求） */
  private String secret;

  /** 承载令牌的请求头 */
  private String header = "Authorization";

  /** 令牌前缀 */
  private String prefix = "Bearer ";

  /** 若依 JWT 中承载在线会话标识的 claim */
  private String sessionIdClaim = "login_user_key";

  /** 若依在线会话在 Redis 中的 key 前缀 */
  private String redisKeyPrefix = "login_tokens:";

  /** 是否校验在线会话仍然存在（开启后若依侧登出、踢人可立即生效） */
  private boolean checkOnline = true;

  /** 免鉴权路径（Ant 风格） */
  private List<String> excludePaths = new ArrayList<>();
}
