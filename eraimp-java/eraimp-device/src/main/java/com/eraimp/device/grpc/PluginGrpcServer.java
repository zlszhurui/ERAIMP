package com.eraimp.device.grpc;

import javax.annotation.PreDestroy;

import com.eraimp.device.grpc.proto.PluginServiceGrpc;

import io.grpc.Server;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * gRPC 服务器：监听 9090，承载元序插件协议（CommandStream 双向流）。
 * 与 Spring Boot HTTP 8090 共存于同一进程。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PluginGrpcServer {

    @Value("${plugin.grpc-port:9090}")
    private int grpcPort;

    private final PluginGrpcService pluginGrpcService;

    private Server server;

    public void start() throws Exception {
        server = NettyServerBuilder.forPort(grpcPort)
                .addService(PluginServiceGrpc.bindService(pluginGrpcService))
                .maxInboundMessageSize(64 * 1024 * 1024)
                .build()
                .start();
        log.info("[plugin] 元序插件协议 gRPC 服务端已启动，端口 {}（机器人插件 platform_address 指向本端口）", grpcPort);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (server != null) {
                server.shutdownNow();
            }
        }));
    }

    public boolean isRunning() {
        return server != null && !server.isShutdown();
    }

    @PreDestroy
    public void stop() {
        if (server != null) {
            server.shutdownNow();
            log.info("[plugin] gRPC 服务端已停止");
        }
    }
}
