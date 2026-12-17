package com.eraimp.device.grpc;

import java.time.LocalDateTime;
import java.util.Map;

import com.eraimp.device.entity.PluginEventLog;
import com.eraimp.device.grpc.proto.PlatformMessage;
import com.eraimp.device.grpc.proto.PluginMessage;
import com.eraimp.device.grpc.proto.PluginServiceGrpc;
import com.eraimp.device.grpc.proto.StreamHeartbeatAck;
import com.eraimp.device.mapper.PluginEventLogMapper;

import io.grpc.stub.StreamObserver;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

/**
 * 元序插件协议服务端核心：CommandStream 双向流。
 *
 * 时序（规范 1.3.2）：
 *  1. 建流后首条消息必须是 StreamRegister（未注册的流收到其余消息一律忽略）；
 *  2. 心跳 ~10s 一条，平台回 heartbeat_ack(action=continue)；
 *  3. 平台下发命令 → 插件按 request_id 回传响应；
 *  4. 插件可随时上报事件（robot.status.update 等）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PluginGrpcService extends PluginServiceGrpc.PluginServiceImplBase {

    private final PluginSessionRegistry registry;
    private final PluginEventLogMapper eventLogMapper;

    @Override
    public StreamObserver<PluginMessage> commandStream(StreamObserver<PlatformMessage> responseObserver) {
        return new StreamObserver<PluginMessage>() {

            private PluginSession session;

            @Override
            public void onNext(PluginMessage message) {
                switch (message.getMessageCase()) {
                    case REGISTER:
                        handleRegister(message.getRegister(), responseObserver);
                        break;
                    case HEARTBEAT:
                        handleHeartbeat(message.getHeartbeat());
                        break;
                    case COMMAND_RESPONSE:
                        handleCommandResponse(message.getCommandResponse());
                        break;
                    case EVENT:
                        handleEvent(message.getEvent());
                        break;
                    default:
                        log.warn("[plugin] 收到未知消息类型: {}", message.getMessageCase());
                }
            }

            @Override
            public void onError(Throwable t) {
                if (session != null) {
                    registry.unbind(session, "stream error: " + t.getMessage());
                }
            }

            @Override
            public void onCompleted() {
                if (session != null) {
                    registry.unbind(session, "stream completed");
                }
            }

            private void handleRegister(com.eraimp.device.grpc.proto.StreamRegister register,
                                       StreamObserver<PlatformMessage> sender) {
                String serial = register.getSerialNumber();
                if (serial == null || serial.trim().isEmpty()) {
                    // 规范：注册必填缺失，直接断流让插件自查
                    responseObserver.onError(new IllegalArgumentException("serial_number is required"));
                    return;
                }
                if (session != null) {
                    // 同一流上重复注册：先解绑旧会话
                    registry.unbind(session, "re-register on same stream");
                }
                session = new PluginSession(serial, sender);
                session.setPluginName(register.getName());
                session.setVendor(register.getVendor());
                session.setVersion(register.getVersion());
                Map<String, String> metadata = register.getMetadataMap();
                session.setDeviceType(metadata.getOrDefault("device_type", ""));
                session.setModel(metadata.getOrDefault("model", ""));
                session.setRobotId(metadata.getOrDefault("robot_id", ""));
                session.setRobotName(metadata.getOrDefault("robot_name", ""));
                session.setCameraStreams(metadata.getOrDefault("camera_streams", ""));
                registry.bind(session);
            }

            private void handleHeartbeat(com.eraimp.device.grpc.proto.StreamHeartbeat heartbeat) {
                if (session == null) {
                    log.warn("[plugin] 未注册的流发送心跳，忽略");
                    return;
                }
                session.touchHeartbeat();
                session.setMetrics(new java.util.HashMap<>(heartbeat.getMetricsMap()));
                // 规范：平台回 ack，action=continue 正常续跑
                session.send(PlatformMessage.newBuilder()
                        .setHeartbeatAck(StreamHeartbeatAck.newBuilder()
                                .setTimestamp(System.currentTimeMillis())
                                .setSuccess(true)
                                .setAction("continue"))
                        .build());
            }

            private void handleCommandResponse(com.eraimp.device.grpc.proto.StreamCommandResponse response) {
                if (session == null) {
                    return;
                }
                boolean matched = session.completePending(response.getRequestId(), response);
                if (!matched) {
                    log.warn("[plugin] 收到无人等待的命令响应: request={} serial={}",
                            response.getRequestId(), session.getSerialNumber());
                }
            }

            private void handleEvent(com.eraimp.device.grpc.proto.StreamEvent event) {
                if (session == null) {
                    return;
                }
                log.debug("[plugin] 事件: type={} source={}", event.getEventType(), event.getSource());
                try {
                    PluginEventLog record = new PluginEventLog();
                    record.setEventType(event.getEventType());
                    record.setSource(event.getSource() != null && !event.getSource().isEmpty()
                            ? event.getSource() : session.getSerialNumber());
                    record.setDataJson(com.google.protobuf.util.JsonFormat.printer()
                            .preservingProtoFieldNames().print(event.getData()));
                    record.setCreateTime(LocalDateTime.now());
                    eventLogMapper.insert(record);
                } catch (Exception e) {
                    log.warn("[plugin] 事件落库失败: {}", e.getMessage());
                }
            }
        };
    }
}
