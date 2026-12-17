package com.eraimp.security.token;

import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 若依在线会话校验：仅判断 Redis 中 {@code login_tokens:{uuid}} 是否存在。
 *
 * <p>只做键存在性判断，不反序列化若依的 LoginUser（其值为 fastjson2 私有语法）。</p>
 */
public class RuoYiSessionService {

  private final StringRedisTemplate redisTemplate;
  private final RuoYiTokenProperties properties;

  public RuoYiSessionService(StringRedisTemplate redisTemplate, RuoYiTokenProperties properties) {
    this.redisTemplate = redisTemplate;
    this.properties = properties;
  }

  /**
   * 会话是否仍然在线。未开启校验或无会话标识时返回 true（由签名校验兜底）。
   */
  public boolean isOnline(String sessionId) {
    if (!properties.isCheckOnline()) {
      return true;
    }
    if (sessionId == null || sessionId.isEmpty()) {
      return false;
    }
    return Boolean.TRUE.equals(redisTemplate.hasKey(properties.getRedisKeyPrefix() + sessionId));
  }
}
