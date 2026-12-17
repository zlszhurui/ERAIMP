package com.eraimp.resource;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 资源库服务启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.eraimp")
@MapperScan("com.eraimp.resource.mapper")
public class ResourceApplication {

  public static void main(String[] args) {
    SpringApplication.run(ResourceApplication.class, args);
  }
}
