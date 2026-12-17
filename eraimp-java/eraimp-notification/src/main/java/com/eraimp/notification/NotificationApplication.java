package com.eraimp.notification;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 通知告警服务启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.eraimp")
@MapperScan("com.eraimp.notification.mapper")
public class NotificationApplication {

  public static void main(String[] args) {
    SpringApplication.run(NotificationApplication.class, args);
  }
}
