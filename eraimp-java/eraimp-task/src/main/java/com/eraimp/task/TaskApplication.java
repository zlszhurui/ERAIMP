package com.eraimp.task;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 任务编排与仿真服务启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.eraimp")
@MapperScan("com.eraimp.task.mapper")
public class TaskApplication {

  public static void main(String[] args) {
    SpringApplication.run(TaskApplication.class, args);
  }
}
