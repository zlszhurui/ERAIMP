package com.eraimp.map;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 地图服务启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.eraimp")
@MapperScan("com.eraimp.map.mapper")
public class MapApplication {

  public static void main(String[] args) {
    SpringApplication.run(MapApplication.class, args);
  }
}
