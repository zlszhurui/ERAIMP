package com.eraimp.common.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;

/**
 * MyBatis Plus 配置类
 */
@Configuration
@MapperScan("com.eraimp.**.mapper")
public class MyBatisPlusConfig {

  /**
   * 分页插件配置
   */
  @Bean
  public MybatisPlusInterceptor mybatisPlusInterceptor() {
    MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
    PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
    // 设置最大每页条数限制，防止恶意请求
    paginationInterceptor.setMaxLimit(500L);
    // 溢出总页数后返回第一页
    paginationInterceptor.setOverflow(true);
    interceptor.addInnerInterceptor(paginationInterceptor);
    return interceptor;
  }
}
