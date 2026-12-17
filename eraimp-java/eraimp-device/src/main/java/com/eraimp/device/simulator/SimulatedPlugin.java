package com.eraimp.device.simulator;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import com.eraimp.device.grpc.proto.PlatformMessage;
import com.eraimp.device.grpc.proto.PluginMessage;
import com.eraimp.device.grpc.proto.PluginServiceGrpc;
import com.eraimp.device.grpc.proto.StreamCommandRequest;
import com.eraimp.device.grpc.proto.StreamCommandResponse;
import com.eraimp.device.grpc.proto.StreamEvent;
import com.eraimp.device.grpc.proto.StreamHeartbeat;
import com.eraimp.device.grpc.proto.StreamRegister;

import com.google.protobuf.Struct;
import com.google.protobuf.Value;
import com.google.protobuf.util.JsonFormat;

import io.grpc.ManagedChannel;
import io.grpc.netty.shaded.io.grpc.netty.NettyChannelBuilder;

import lombok.extern.slf4j.Slf4j;

/**
 * 内置机器人插件模拟器：按《元序插件接入规范》模拟真实插件行为，
 * 用于本地联调（注册 → 心跳 → 响应命令 → 上报状态事件），也可为驾驶舱提供演示数据。
 */
@Slf4j
public class SimulatedPlugin {

    private final String serialNumber;
    private final String pluginName;
    private final String vendor;
    private final String model;
    private final String robotName;
    private final String deviceType;
    private final String target;
    private final Random random;

    private ManagedChannel channel;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicReference<io.grpc.stub.StreamObserver<PluginMessage>> requestObserver = new AtomicReference<>();
    private final CountDownLatch registered = new CountDownLatch(1);

    /** 状态机演示位（位置/电量随时间演化） */
    private volatile double x;
    private volatile double y;
    private volatile double theta;
    private volatile int battery;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public SimulatedPlugin(String serialNumber, String pluginName, String vendor, String model,
                           String robotName, String deviceType, String target) {
        this.serialNumber = serialNumber;
        this.pluginName = pluginName;
        this.vendor = vendor;
        this.model = model;
        this.robotName = robotName;
        this.deviceType = deviceType;
        this.target = target;
        this.random = new Random(serialNumber.hashCode());
        this.x = 20 + random.nextInt(40);
        this.y = 20 + random.nextInt(30);
        this.theta = random.nextInt(360);
        this.battery = 60 + random.nextInt(35);
    }

    public void start() {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        channel = NettyChannelBuilder.forTarget(target)
                .usePlaintext()
                .maxInboundMessageSize(64 * 1024 * 1024)
                .build();
        PluginServiceGrpc.PluginServiceStub stub = PluginServiceGrpc.newStub(channel);
        requestObserver.set(stub.commandStream(new io.grpc.stub.StreamObserver<PlatformMessage>() {
            @Override
            public void onNext(PlatformMessage message) {
                switch (message.getMessageCase()) {
                    case COMMAND_REQUEST:
                        handleCommand(message.getCommandRequest());
                        break;
                    case HEARTBEAT_ACK:
                        // action=continue 正常；shutdown/reload 时停止模拟
                        String action = message.getHeartbeatAck().getAction();
                        if ("shutdown".equals(action) || "reload".equals(action)) {
                            log.info("[simulator] {} 收到平台指令 {}，停止", serialNumber, action);
                            stop();
                        }
                        break;
                    default:
                        break;
                }
            }

            @Override
            public void onError(Throwable t) {
                log.warn("[simulator] {} 流异常: {}", serialNumber, t.getMessage());
                running.set(false);
            }

            @Override
            public void onCompleted() {
                log.info("[simulator] {} 平台关闭了流", serialNumber);
                running.set(false);
            }
        }));

        // 1. 注册（首条消息）
        send(PluginMessage.newBuilder().setRegister(StreamRegister.newBuilder()
                .setName(pluginName)
                .setVendor(vendor)
                .setVersion("1.0.0")
                .setSerialNumber(serialNumber)
                .putMetadata("device_type", deviceType)
                .putMetadata("model", model)
                .putMetadata("robot_id", serialNumber)
                .putMetadata("robot_name", robotName)
                .putMetadata("camera_streams", "[{\"id\":\"front\",\"name\":\"前摄\",\"type\":\"front\",\"rtsp_url\":\"rtsp://demo/" + serialNumber + "/front\",\"resolution\":\"hd\",\"default\":true}]")
                .build()).build());
        registered.countDown();
        log.info("[simulator] {} 已注册（{} {}）", serialNumber, vendor, model);

        // 2. 心跳：10s 一条，带 metrics
        scheduler.scheduleAtFixedRate(this::sendHeartbeat, 10, 10, TimeUnit.SECONDS);
        // 3. 状态事件：15s 一条 robot.status.update（位置/电量演化）
        scheduler.scheduleAtFixedRate(this::sendStatusEvent, 15, 15, TimeUnit.SECONDS);
    }

    private void sendHeartbeat() {
        try {
            if (!running.get()) {
                return;
            }
            // 电量演化：缓慢下降，低于 25 回充
            if (battery > 25) {
                battery = Math.max(20, battery - random.nextInt(2));
            } else {
                battery = Math.min(100, battery + 5);
            }
            send(PluginMessage.newBuilder().setHeartbeat(StreamHeartbeat.newBuilder()
                    .setPluginId(pluginName)
                    .setTimestamp(System.currentTimeMillis())
                    .setStatus("running")
                    .putMetrics("cpu_percent", String.format("%.1f", 2 + random.nextDouble() * 8))
                    .putMetrics("memory_mb", String.format("%.1f", 120 + random.nextDouble() * 60))
                    .putMetrics("thread_count", String.valueOf(8 + random.nextInt(6)))
                    .putMetrics("uptime_seconds", String.valueOf(System.currentTimeMillis() / 1000 % 86400))
                    .putMetrics("machine_cpu_percent", String.format("%.1f", 10 + random.nextDouble() * 30))
                    .putMetrics("machine_disk_percent", String.format("%.1f", 30 + random.nextDouble() * 20))
                    .build()).build());
        } catch (Exception e) {
            log.warn("[simulator] {} 心跳失败: {}", serialNumber, e.getMessage());
        }
    }

    private void sendStatusEvent() {
        try {
            if (!running.get()) {
                return;
            }
            // 位置演化：随机漫步
            x = Math.max(2, Math.min(98, x + (random.nextDouble() - 0.5) * 8));
            y = Math.max(2, Math.min(78, y + (random.nextDouble() - 0.5) * 6));
            theta = (theta + (random.nextDouble() - 0.5) * 60 + 360) % 360;
            Struct.Builder data = Struct.newBuilder();
            data.putFields("x", Value.newBuilder().setNumberValue(x).build());
            data.putFields("y", Value.newBuilder().setNumberValue(y).build());
            data.putFields("theta", Value.newBuilder().setNumberValue(theta).build());
            data.putFields("battery", Value.newBuilder().setNumberValue(battery).build());
            data.putFields("state", Value.newBuilder().setStringValue(battery <= 25 ? "charging" : "idle").build());
            send(PluginMessage.newBuilder().setEvent(StreamEvent.newBuilder()
                    .setEventType("robot.status.update")
                    .setSource(serialNumber)
                    .setTimestamp(System.currentTimeMillis())
                    .setData(data)
                    .build()).build());
        } catch (Exception e) {
            log.warn("[simulator] {} 状态事件失败: {}", serialNumber, e.getMessage());
        }
    }

    /** 命令响应：get_robot_status 返回实时状态，其余命令模拟受理成功 */
    private void handleCommand(StreamCommandRequest request) {
        long start = System.currentTimeMillis();
        StreamCommandResponse.Builder resp = StreamCommandResponse.newBuilder()
                .setRequestId(request.getRequestId());
        try {
            String command = request.getCommand();
            if ("get_robot_status".equals(command) || "get_robot_info".equals(command)) {
                Struct.Builder result = Struct.newBuilder();
                result.putFields("success", Value.newBuilder().setBoolValue(true).build());
                result.putFields("state", Value.newBuilder().setStringValue(battery <= 25 ? "charging" : "idle").build());
                result.putFields("battery", Value.newBuilder().setNumberValue(battery).build());
                Struct.Builder pose = Struct.newBuilder();
                pose.putFields("x", Value.newBuilder().setNumberValue(x).build());
                pose.putFields("y", Value.newBuilder().setNumberValue(y).build());
                pose.putFields("theta", Value.newBuilder().setNumberValue(theta).build());
                result.putFields("current_pose", Value.newBuilder().setStructValue(pose).build());
                result.putFields("model", Value.newBuilder().setStringValue(model).build());
                result.putFields("name", Value.newBuilder().setStringValue(robotName).build());
                resp.setSuccess(true).setResult(result);
            } else {
                Struct.Builder result = Struct.newBuilder();
                result.putFields("success", Value.newBuilder().setBoolValue(true).build());
                result.putFields("message", Value.newBuilder()
                        .setStringValue("命令已受理(模拟): " + command).build());
                resp.setSuccess(true).setResult(result);
            }
        } catch (Exception e) {
            resp.setSuccess(false).setErrorMessage(e.getMessage()).setErrorCode("internal_error");
        }
        resp.setDurationMs(System.currentTimeMillis() - start);
        send(PluginMessage.newBuilder().setCommandResponse(resp).build());
    }

    private void send(PluginMessage message) {
        io.grpc.stub.StreamObserver<PluginMessage> observer = requestObserver.get();
        if (observer != null && running.get()) {
            try {
                observer.onNext(message);
            } catch (Exception e) {
                running.set(false);
            }
        }
    }

    public void stop() {
        running.set(false);
        scheduler.shutdownNow();
        try {
            io.grpc.stub.StreamObserver<PluginMessage> observer = requestObserver.get();
            if (observer != null) {
                observer.onCompleted();
            }
        } catch (Exception ignore) {
            // 忽略
        }
        if (channel != null) {
            channel.shutdownNow();
        }
        log.info("[simulator] {} 已停止", serialNumber);
    }
}
