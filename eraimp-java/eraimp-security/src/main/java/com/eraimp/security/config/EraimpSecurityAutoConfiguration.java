package com.eraimp.security.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

import com.eraimp.security.token.RuoYiSessionService;
import com.eraimp.security.token.RuoYiTokenParser;
import com.eraimp.security.token.RuoYiTokenProperties;

/**
 * 若依令牌校验自动装配。
 *
 * <p>仅在配置了 {@code eraimp.ruoyi.token.secret} 时生效，避免未接入若依鉴权的服务被强制装配。</p>
 */
@AutoConfiguration
@ConditionalOnProperty(prefix = "eraimp.ruoyi.token", name = "secret")
@EnableConfigurationProperties(RuoYiTokenProperties.class)
public class EraimpSecurityAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean
  public RuoYiTokenParser ruoYiTokenParser(RuoYiTokenProperties properties) {
    return new RuoYiTokenParser(properties);
  }

  @Bean
  @ConditionalOnMissingBean
  public RuoYiSessionService ruoYiSessionService(StringRedisTemplate stringRedisTemplate,
      RuoYiTokenProperties properties) {
    return new RuoYiSessionService(stringRedisTemplate, properties);
  }
}
