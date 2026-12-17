package com.eraimp.gateway.filter;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;

import com.eraimp.security.RuoYiSecurityConstants;
import com.eraimp.security.token.RuoYiSessionService;
import com.eraimp.security.token.RuoYiTokenParser;
import com.eraimp.security.token.RuoYiTokenProperties;
import com.eraimp.security.token.RuoYiUser;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * 若依令牌统一鉴权过滤器。
 *
 * <p>校验令牌签名与在线会话，通过后剔除客户端伪造的身份头并重新写入
 * {@code X-User-Id}、{@code X-Username}、{@code X-Dept-Id}、{@code X-Admin}、{@code X-Roles}，
 * 下游服务直接读取请求头即可，无需重复校验。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RuoYiAuthGlobalFilter implements GlobalFilter, Ordered {

  private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

  private static final String MSG_MISSING_TOKEN = "{\"code\":401,\"msg\":\"认证失败，无法访问系统资源\"}";
  private static final String MSG_INVALID_TOKEN = "{\"code\":401,\"msg\":\"登录状态已过期，请重新登录\"}";

  private final RuoYiTokenParser tokenParser;
  private final RuoYiSessionService sessionService;
  private final RuoYiTokenProperties properties;

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    ServerHttpRequest request = exchange.getRequest();
    String path = request.getURI().getPath();

    ServerHttpRequest.Builder builder = request.mutate();
    // 无条件剔除客户端自带的身份头，避免绕过网关伪造身份
    builder.headers(headers -> RuoYiSecurityConstants.IDENTITY_HEADERS.forEach(headers::remove));

    // 预检请求与免鉴权路径直接放行
    if (HttpMethod.OPTIONS.equals(request.getMethod()) || isExcluded(path)) {
      return chain.filter(exchange.mutate().request(builder.build()).build());
    }

    String token = resolveToken(request);
    if (token == null) {
      log.debug("请求缺少令牌 path={}", path);
      return unauthorized(exchange, MSG_MISSING_TOKEN);
    }

    RuoYiUser user;
    try {
      user = tokenParser.parse(token);
    } catch (Exception e) {
      log.debug("令牌校验失败 path={} reason={}", path, e.getMessage());
      return unauthorized(exchange, MSG_INVALID_TOKEN);
    }

    if (!sessionService.isOnline(user.getSessionId())) {
      log.debug("令牌对应的若依会话已失效 sessionId={}", user.getSessionId());
      return unauthorized(exchange, MSG_INVALID_TOKEN);
    }

    builder.header(RuoYiSecurityConstants.HEADER_USER_ID, asText(user.getUserId()));
    builder.header(RuoYiSecurityConstants.HEADER_USERNAME, asText(user.getUsername()));
    builder.header(RuoYiSecurityConstants.HEADER_DEPT_ID, asText(user.getDeptId()));
    builder.header(RuoYiSecurityConstants.HEADER_ADMIN, String.valueOf(user.isAdmin()));
    builder.header(RuoYiSecurityConstants.HEADER_ROLES, user.roleHeaderValue());

    ServerWebExchange mutated = exchange.mutate().request(builder.build()).build();
    return chain.filter(mutated);
  }

  private boolean isExcluded(String path) {
    List<String> excludePaths = properties.getExcludePaths();
    if (excludePaths == null || excludePaths.isEmpty()) {
      return false;
    }
    for (String pattern : excludePaths) {
      if (PATH_MATCHER.match(pattern, path)) {
        return true;
      }
    }
    return false;
  }

  private String resolveToken(ServerHttpRequest request) {
    String raw = request.getHeaders().getFirst(properties.getHeader());
    if (raw == null) {
      return null;
    }
    String prefix = properties.getPrefix();
    if (prefix != null && !prefix.isEmpty()) {
      if (!raw.startsWith(prefix)) {
        return null;
      }
      raw = raw.substring(prefix.length());
    }
    String token = raw.trim();
    return token.isEmpty() ? null : token;
  }

  private static String asText(Object value) {
    return value == null ? "" : String.valueOf(value);
  }

  private Mono<Void> unauthorized(ServerWebExchange exchange, String body) {
    ServerHttpResponse response = exchange.getResponse();
    response.setStatusCode(HttpStatus.UNAUTHORIZED);
    response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
    DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
    return response.writeWith(Mono.just(buffer));
  }

  @Override
  public int getOrder() {
    return Ordered.HIGHEST_PRECEDENCE + 100;
  }
}
