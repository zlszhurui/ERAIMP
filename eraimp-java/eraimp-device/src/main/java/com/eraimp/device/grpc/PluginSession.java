package com.eraimp.device.grpc;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import com.eraimp.device.grpc.proto.PlatformMessage;
import com.eraimp.device.grpc.proto.StreamCommandResponse;

import io.grpc.stub.StreamObserver;

/**
 * 一条已建立的 CommandStream 会话（对应一台在线机器人的插件连接）。
 * 持有下行观察者（平台 → 插件）与挂起中的命令请求表。
 */
public class PluginSession {

    private final String serialNumber;
    private final StreamObserver<PlatformMessage> sender;
    private final long registeredAt = System.currentTimeMillis();

    private volatile String pluginName = "";
    private volatile String vendor = "";
    private volatile String version = "";
    private volatile String deviceType = "";
    private volatile String model = "";
    private volatile String robotId = "";
    private volatile String robotName = "";
    private volatile String cameraStreams = "";
    private volatile long lastHeartbeatAt;
    private volatile Map<String, String> metrics = Collections.emptyMap();
    private volatile boolean closed;

    /** request_id → 等待插件响应的 Future */
    private final ConcurrentMap<String, CompletableFuture<StreamCommandResponse>> pending = new ConcurrentHashMap<>();

    public PluginSession(String serialNumber, StreamObserver<PlatformMessage> sender) {
        this.serialNumber = serialNumber;
        this.sender = sender;
        this.lastHeartbeatAt = System.currentTimeMillis();
    }

    /** 平台 → 插件：发送一条消息（连接已断时静默失败，由注册表负责清理） */
    public void send(PlatformMessage message) {
        if (closed) {
            return;
        }
        try {
            synchronized (sender) {
                sender.onNext(message);
            }
        } catch (Exception e) {
            closed = true;
        }
    }

    /** 关闭会话并让所有挂起命令立即失败 */
    public void close(String reason) {
        if (closed) {
            return;
        }
        closed = true;
        for (Map.Entry<String, CompletableFuture<StreamCommandResponse>> e : pending.entrySet()) {
            e.getValue().completeExceptionally(new IllegalStateException("连接已断开: " + reason));
        }
        pending.clear();
        try {
            sender.onCompleted();
        } catch (Exception ignore) {
            // 连接可能已由对端关闭
        }
    }

    public CompletableFuture<StreamCommandResponse> newPending(String requestId) {
        CompletableFuture<StreamCommandResponse> f = new CompletableFuture<>();
        pending.put(requestId, f);
        return f;
    }

    public boolean completePending(String requestId, StreamCommandResponse response) {
        CompletableFuture<StreamCommandResponse> f = pending.remove(requestId);
        if (f != null) {
            f.complete(response);
            return true;
        }
        return false;
    }

    /** 在线判定：30 秒内有心跳即在线 */
    public boolean isOnline() {
        return !closed && System.currentTimeMillis() - lastHeartbeatAt < 30_000L;
    }

    // ==================== getter / setter ====================

    public String getSerialNumber() { return serialNumber; }
    public StreamObserver<PlatformMessage> getSender() { return sender; }
    public long getRegisteredAt() { return registeredAt; }
    public String getPluginName() { return pluginName; }
    public void setPluginName(String pluginName) { this.pluginName = pluginName; }
    public String getVendor() { return vendor; }
    public void setVendor(String vendor) { this.vendor = vendor; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public String getDeviceType() { return deviceType; }
    public void setDeviceType(String deviceType) { this.deviceType = deviceType; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getRobotId() { return robotId; }
    public void setRobotId(String robotId) { this.robotId = robotId; }
    public String getRobotName() { return robotName; }
    public void setRobotName(String robotName) { this.robotName = robotName; }
    public String getCameraStreams() { return cameraStreams; }
    public void setCameraStreams(String cameraStreams) { this.cameraStreams = cameraStreams; }
    public long getLastHeartbeatAt() { return lastHeartbeatAt; }
    public void touchHeartbeat() { this.lastHeartbeatAt = System.currentTimeMillis(); }
    public Map<String, String> getMetrics() { return metrics; }
    public void setMetrics(Map<String, String> metrics) { this.metrics = metrics == null ? Collections.emptyMap() : metrics; }
    public boolean isClosed() { return closed; }
    public int getPendingCount() { return pending.size(); }
}
