package com.eraimp.auth.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置类
 * 配置CORS跨域支持
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

  @Override
  public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/**")
        // 允许所有来源
        .allowedOriginPatterns("*")
        // 允许所有HTTP方法
        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
        // 允许所有请求头
        .allowedHeaders("*")
        // 允许携带凭证
        .allowCredentials(true)
        // 预检请求缓存时间（秒）
        .maxAge(3600);
  }
}
