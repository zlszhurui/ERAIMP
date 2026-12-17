package com.eraimp.device;

import com.eraimp.device.grpc.PluginGrpcServer;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 设备管理服务启动类
 *
 * HTTP 8090：REST 管理接口（经网关暴露）
 * gRPC 9090：元序机器人插件协议服务端（CommandStream 双向流，插件直连）
 */
@Slf4j
@SpringBootApplication
@ComponentScan(basePackages = "com.eraimp")
@MapperScan("com.eraimp.device.mapper")
@RequiredArgsConstructor
public class DeviceServiceApplication {

  private final PluginGrpcServer pluginGrpcServer;

  public static void main(String[] args) {
    SpringApplication.run(DeviceServiceApplication.class, args);
  }

  @javax.annotation.PostConstruct
  public void startGrpcServer() {
    try {
      pluginGrpcServer.start();
    } catch (Exception e) {
      log.error("[plugin] gRPC 服务端启动失败: {}", e.getMessage(), e);
    }
  }
}
