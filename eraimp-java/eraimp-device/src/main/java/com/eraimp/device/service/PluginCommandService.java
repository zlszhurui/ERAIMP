package com.eraimp.device.service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import com.eraimp.device.entity.PluginCommandLog;
import com.eraimp.device.grpc.PluginSession;
import com.eraimp.device.grpc.PluginSessionRegistry;
import com.eraimp.device.grpc.proto.PlatformMessage;
import com.eraimp.device.grpc.proto.StreamCommandRequest;
import com.eraimp.device.grpc.proto.StreamCommandResponse;
import com.eraimp.device.mapper.PluginCommandLogMapper;

import com.google.protobuf.Struct;
import com.google.protobuf.util.JsonFormat;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

/**
 * 命令下发：REST → gRPC CommandStream → 插件执行 → request_id 关联回传。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PluginCommandService {

    private final PluginSessionRegistry registry;
    private final PluginCommandLogMapper commandLogMapper;

    /**
     * 向指定机器人下发命令并同步等待结果。
     *
     * @param serialNumber  机器人序列号
     * @param capabilityId  能力ID（robot.control 等）
     * @param command       命令名（stand 等）
     * @param parameters    命令参数（JSON 对象）
     * @param timeoutMs     超时毫秒（缺省 10s）
     */
    public Map<String, Object> sendCommand(String serialNumber, String capabilityId, String command,
                                           Map<String, Object> parameters, Long timeoutMs) {
        PluginSession session = registry.get(serialNumber);
        if (session == null || !session.isOnline()) {
            throw new IllegalStateException("机器人不在线或未注册: " + serialNumber);
        }
        long timeout = timeoutMs == null || timeoutMs <= 0 ? 10_000L : timeoutMs;
        String requestId = UUID.randomUUID().toString();

        // 参数 Map → Struct
        Struct.Builder structBuilder = Struct.newBuilder();
        try {
            if (parameters != null && !parameters.isEmpty()) {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                String json = mapper.writeValueAsString(parameters);
                JsonFormat.parser().ignoringUnknownFields().merge(json, structBuilder);
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("parameters 无法转换为协议参数: " + e.getMessage());
        }

        StreamCommandRequest request = StreamCommandRequest.newBuilder()
                .setRequestId(requestId)
                .setRobotId(session.getRobotId())
                .setCapabilityId(capabilityId == null ? "" : capabilityId)
                .setCommand(command == null ? "" : command)
                .setParameters(structBuilder)
                .setTimeoutMs(timeout)
                .build();

        Map<String, Object> paramsForLog = parameters;
        long start = System.currentTimeMillis();
        StreamCommandResponse response = null;
        String errorMessage = null;
        try {
            java.util.concurrent.CompletableFuture<StreamCommandResponse> future = session.newPending(requestId);
            session.send(PlatformMessage.newBuilder().setCommandRequest(request).build());
            response = future.get(timeout + 3_000L, TimeUnit.MILLISECONDS);
        } catch (IllegalStateException e) {
            errorMessage = e.getMessage();
        } catch (java.util.concurrent.TimeoutException e) {
            errorMessage = "命令执行超时(" + timeout + "ms)";
        } catch (Exception e) {
            errorMessage = "命令下发失败: " + e.getMessage();
        }

        Map<String, Object> result = new LinkedHashMap<>();
        boolean success = response != null && response.getSuccess();
        result.put("requestId", requestId);
        result.put("serialNumber", serialNumber);
        result.put("capabilityId", capabilityId);
        result.put("command", command);
        result.put("success", success);
        if (response != null) {
            result.put("result", structToMap(response.getResult()));
            if (!response.getErrorMessage().isEmpty()) {
                result.put("errorMessage", response.getErrorMessage());
            }
            if (!response.getErrorCode().isEmpty()) {
                result.put("errorCode", response.getErrorCode());
            }
            result.put("durationMs", response.getDurationMs());
        } else {
            result.put("errorMessage", errorMessage);
            result.put("durationMs", System.currentTimeMillis() - start);
        }

        saveLog(requestId, serialNumber, capabilityId, command, paramsForLog, success, result, errorMessage, response);
        return result;
    }

    private Map<String, Object> structToMap(Struct struct) {
        try {
            String json = JsonFormat.printer().preservingProtoFieldNames().print(struct);
            return new com.fasterxml.jackson.databind.ObjectMapper().readValue(json, Map.class);
        } catch (Exception e) {
            return new LinkedHashMap<>();
        }
    }

    private void saveLog(String requestId, String serialNumber, String capabilityId, String command,
                         Map<String, Object> parameters, boolean success, Map<String, Object> result,
                         String errorMessage, StreamCommandResponse response) {
        try {
            PluginCommandLog record = new PluginCommandLog();
            record.setRequestId(requestId);
            record.setSerialNumber(serialNumber);
            record.setCapabilityId(capabilityId);
            record.setCommand(command);
            record.setParamsJson(parameters == null ? "{}" : new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(parameters));
            record.setSuccess(success ? 1 : 0);
            record.setResultJson(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(result));
            record.setErrorMessage(errorMessage != null ? errorMessage
                    : (response != null ? response.getErrorMessage() : ""));
            record.setDurationMs(response != null ? response.getDurationMs() : 0L);
            record.setCreateTime(LocalDateTime.now());
            commandLogMapper.insert(record);
        } catch (Exception e) {
            log.warn("[plugin] 命令日志落库失败: {}", e.getMessage());
        }
    }
}
