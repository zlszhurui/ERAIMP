package com.eraimp.security.token;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.crypto.SecretKey;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * 若依令牌解析器：校验 HS512 签名并读取身份声明。
 *
 * <p>密钥与若依后端 {@code token.secret} 完全一致，且按 UTF-8 原始字节参与签名，
 * 因此若依签发的令牌可在此校验，无需反序列化 Redis 中的 LoginUser。</p>
 */
public class RuoYiTokenParser {

  /** HS512 要求的最小密钥长度（字节） */
  private static final int MIN_SECRET_BYTES = 64;

  private static final String CLAIM_SUBJECT = "sub";
  private static final String CLAIM_USER_ID = "userId";
  private static final String CLAIM_DEPT_ID = "deptId";
  private static final String CLAIM_ADMIN = "admin";
  private static final String CLAIM_ROLES = "roles";
  private static final String CLAIM_PERMISSIONS = "permissions";

  private final String sessionIdClaim;
  private final SecretKey key;

  public RuoYiTokenParser(RuoYiTokenProperties properties) {
    this.sessionIdClaim = properties.getSessionIdClaim();
    String secret = properties.getSecret();
    byte[] keyBytes = secret == null ? new byte[0] : secret.getBytes(StandardCharsets.UTF_8);
    if (keyBytes.length < MIN_SECRET_BYTES) {
      throw new IllegalStateException("eraimp.ruoyi.token.secret 长度不足 " + MIN_SECRET_BYTES
          + " 字节（HS512 要求），当前为 " + keyBytes.length + " 字节");
    }
    this.key = Keys.hmacShaKeyFor(keyBytes);
  }

  /**
   * 校验并解析令牌。签名非法、格式错误等异常交由调用方处理。
   */
  public RuoYiUser parse(String token) {
    Claims claims = Jwts.parserBuilder()
        .setSigningKey(key)
        .build()
        .parseClaimsJws(token)
        .getBody();

    RuoYiUser user = new RuoYiUser();
    user.setSessionId(asString(claims.get(sessionIdClaim)));
    user.setUsername(asString(claims.get(CLAIM_SUBJECT)));
    user.setUserId(asLong(claims.get(CLAIM_USER_ID)));
    user.setDeptId(asLong(claims.get(CLAIM_DEPT_ID)));
    user.setAdmin(Boolean.parseBoolean(asString(claims.get(CLAIM_ADMIN))));
    user.setRoles(asStringList(claims.get(CLAIM_ROLES)));
    user.setPermissions(asStringList(claims.get(CLAIM_PERMISSIONS)));
    return user;
  }

  private static String asString(Object value) {
    return value == null ? null : String.valueOf(value);
  }

  private static Long asLong(Object value) {
    if (value == null) {
      return null;
    }
    if (value instanceof Number) {
      return ((Number) value).longValue();
    }
    try {
      return Long.valueOf(String.valueOf(value).trim());
    } catch (NumberFormatException e) {
      return null;
    }
  }

  private static List<String> asStringList(Object value) {
    List<String> result = new ArrayList<>();
    if (value instanceof Collection) {
      for (Object item : (Collection<?>) value) {
        if (item != null) {
          result.add(String.valueOf(item));
        }
      }
    } else if (value != null) {
      for (String item : String.valueOf(value).split(",")) {
        String trimmed = item.trim();
        if (!trimmed.isEmpty()) {
          result.add(trimmed);
        }
      }
    }
    return result;
  }
}
