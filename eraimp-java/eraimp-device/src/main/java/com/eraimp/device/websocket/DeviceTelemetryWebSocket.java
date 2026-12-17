package com.eraimp.device.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.eraimp.device.dto.response.TelemetryDTO;
import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ServerEndpoint("/ws/device/{deviceId}/telemetry")
public class DeviceTelemetryWebSocket {

    private static final Logger log = LoggerFactory.getLogger(DeviceTelemetryWebSocket.class);

    private static final Map<String, Session> SESSIONS = new ConcurrentHashMap<>();
    private static final ObjectMapper MAPPER = createMapper();

    private static ObjectMapper createMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

    @OnOpen
    public void onOpen(Session session, @PathParam("deviceId") String deviceId) {
        SESSIONS.put(deviceId, session);
        log.info("WebSocket 连接: deviceId={}, sessionId={}", deviceId, session.getId());
    }

    @OnClose
    public void onClose(Session session, @PathParam("deviceId") String deviceId) {
        SESSIONS.remove(deviceId);
        log.info("WebSocket 断开: deviceId={}", deviceId);
    }

    @OnError
    public void onError(Session session, @PathParam("deviceId") String deviceId, Throwable error) {
        log.error("WebSocket 错误: deviceId={}", deviceId, error);
        SESSIONS.remove(deviceId);
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        log.debug("收到消息: {}", message);
    }

    public static void sendTelemetry(String deviceId, TelemetryDTO telemetry) {
        Session session = SESSIONS.get(deviceId);
        if (session != null && session.isOpen()) {
            try {
                String json = MAPPER.writeValueAsString(telemetry);
                session.getBasicRemote().sendText(json);
            } catch (IOException e) {
                log.error("推送遥测数据失败: deviceId={}", deviceId, e);
            }
        }
    }
}
