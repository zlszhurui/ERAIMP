package com.eraimp.device.simulator;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

import com.eraimp.device.grpc.PluginGrpcServer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 插件模拟器装配：gRPC 服务端就绪后启动若干模拟机器人插件。
 * 演示/联调用，生产环境置 plugin.simulator.enabled=false 关闭。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PluginSimulatorLauncher {

    private final PluginGrpcServer grpcServer;

    @Value("${plugin.simulator.enabled:true}")
    private boolean enabled;

    @Value("${plugin.simulator.target:localhost:9090}")
    private String target;

    @Value("${plugin.grpc-port:9090}")
    private int grpcPort;

    private final List<SimulatedPlugin> plugins = new ArrayList<>();

    @PostConstruct
    public void init() {
        if (!enabled) {
            log.info("[simulator] 插件模拟器已关闭（plugin.simulator.enabled=false）");
            return;
        }
        // 等待 gRPC 服务端就绪后再连
        Thread starter = new Thread(() -> {
            int waited = 0;
            while (!grpcServer.isRunning() && waited < 30_000) {
                try {
                    Thread.sleep(500);
                    waited += 500;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            if (!grpcServer.isRunning()) {
                log.warn("[simulator] gRPC 服务端未就绪，模拟器不启动");
                return;
            }
            String realTarget = target.replace("9090", String.valueOf(grpcPort));
            register(new SimulatedPlugin("DEMO-ROB-0001", "demo-robot-plugin", "demo",
                    "CMCC-Patrol-01", "巡检1号", "robot", realTarget));
            register(new SimulatedPlugin("DEMO-DEEP-0002", "deep-robot-plugin", "deep",
                    "CMCC-Go2", "四足巡检犬", "robotdog", realTarget));
            log.info("[simulator] 2 台模拟机器人插件已连接 {}", realTarget);
        }, "plugin-simulator-starter");
        starter.setDaemon(true);
        starter.start();
    }

    private void register(SimulatedPlugin plugin) {
        plugin.start();
        plugins.add(plugin);
    }

    @PreDestroy
    public void shutdown() {
        for (SimulatedPlugin p : plugins) {
            p.stop();
        }
    }
}
