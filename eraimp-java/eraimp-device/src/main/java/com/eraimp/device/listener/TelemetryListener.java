package com.eraimp.device.listener;

import com.eraimp.device.engine.AlarmEngine;
import com.eraimp.device.engine.TrackSampler;
import com.eraimp.device.service.TelemetryService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.Map;

/**
 * 遥测数据接收器
 * 当前版本通过 REST API 直接接收 (Go 边缘层 HTTP 回调)
 * 后续网络恢复后切换为 Kafka 消费者: @KafkaListener(topics = {"sensor-data","device-status"})
 *
 * P1 增强：
 *  - pose 遥测 → TrackSampler 轨迹采样落库
 *  - pose/battery 遥测含 soc → AlarmEngine 告警规则匹配落库
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TelemetryListener {

    private final TelemetryService telemetryService;
    private final TrackSampler trackSampler;
    private final AlarmEngine alarmEngine;
    private final ObjectMapper objectMapper;

    public void onTelemetry(String deviceCode, String sensorType, String sensorDataJson) {
        telemetryService.saveTelemetry(deviceCode, sensorType, sensorDataJson);

        // P1 链路：解析遥测JSON挂接轨迹采样与告警引擎
        try {
            JsonNode data = objectMapper.readTree(sensorDataJson);
            if ("pose".equals(sensorType)) {
                trackSampler.onPose(deviceCode, data);
                if (hasFieldIgnoreCase(data, "soc")) {
                    alarmEngine.onBatteryTelemetry(deviceCode, data);
                }
            } else if ("battery".equals(sensorType) || "power".equals(sensorType)) {
                alarmEngine.onBatteryTelemetry(deviceCode, data);
            }
        } catch (Exception e) {
            log.warn("P1链路处理失败(不影响遥测入库): deviceCode={}, type={}, error={}",
                    deviceCode, sensorType, e.getMessage());
        }

        log.debug("遥测数据已处理: deviceCode={}, type={}", deviceCode, sensorType);
    }

    /** soc 字段可能为 soc/battery/socPercent 等命名，做大小写与常见别名兼容 */
    private boolean hasFieldIgnoreCase(JsonNode data, String field) {
        Iterator<Map.Entry<String, JsonNode>> it = data.fields();
        while (it.hasNext()) {
            Map.Entry<String, JsonNode> entry = it.next();
            if (entry.getKey().equalsIgnoreCase(field)) {
                return true;
            }
        }
        return data.has("battery") || data.has("socPercent") || data.has("batteryPercent");
    }
}
