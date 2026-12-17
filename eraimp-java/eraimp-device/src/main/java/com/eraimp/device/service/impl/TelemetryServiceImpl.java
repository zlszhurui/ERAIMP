package com.eraimp.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eraimp.device.dto.response.TelemetryDTO;
import com.eraimp.device.entity.Device;
import com.eraimp.device.entity.SensorTelemetry;
import com.eraimp.device.mapper.DeviceMapper;
import com.eraimp.device.mapper.SensorTelemetryMapper;
import com.eraimp.device.service.TelemetryService;
import com.eraimp.device.websocket.DeviceTelemetryWebSocket;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelemetryServiceImpl implements TelemetryService {

    private final SensorTelemetryMapper telemetryMapper;
    private final DeviceMapper deviceMapper;
    private final ObjectMapper objectMapper;

    @Override
    public void saveTelemetry(String deviceCode, String sensorType, String sensorDataJson) {
        SensorTelemetry telemetry = new SensorTelemetry();
        telemetry.setDeviceCode(deviceCode);
        telemetry.setSensorType(sensorType);
        telemetry.setSensorData(sensorDataJson);
        telemetry.setQuality("good");
        telemetry.setCreatedAt(LocalDateTime.now());

        // deviceCode → deviceId 查询 (简化: 从 sensorDataJson 中提取或从 device 表查询)
        try {
            Map<String, Object> data = objectMapper.readValue(sensorDataJson, new TypeReference<Map<String, Object>>() {});
            Object deviceIdVal = data.get("deviceId");
            if (deviceIdVal != null) {
                telemetry.setDeviceId(Long.valueOf(deviceIdVal.toString()));
            }
        } catch (Exception e) {
            log.warn("解析 sensorData 获取 deviceId 失败: {}", e.getMessage());
        }

        // sensorData 未携带 deviceId 时，按 deviceCode 回查 device 表（device_id 列 NOT NULL）
        if (telemetry.getDeviceId() == null) {
            Device device = deviceMapper.selectOne(new LambdaQueryWrapper<Device>()
                    .eq(Device::getDeviceCode, deviceCode).last("LIMIT 1"));
            telemetry.setDeviceId(device != null ? device.getId() : 0L);
        }

        telemetryMapper.insert(telemetry);
        log.debug("遥测数据已入库: deviceCode={}, type={}", deviceCode, sensorType);

        // WebSocket 推送
        TelemetryDTO dto = new TelemetryDTO();
        dto.setDeviceId(telemetry.getDeviceId());
        dto.setDeviceCode(deviceCode);
        dto.setSensorType(sensorType);
        try {
            dto.setSensorData(objectMapper.readValue(sensorDataJson, new TypeReference<Map<String, Object>>() {}));
        } catch (Exception e) {
            dto.setSensorData(Collections.<String, Object>singletonMap("raw", sensorDataJson));
        }
        dto.setQuality("good");
        dto.setCreatedAt(telemetry.getCreatedAt());

        String deviceIdStr = telemetry.getDeviceId() != null ? telemetry.getDeviceId().toString() : deviceCode;
        DeviceTelemetryWebSocket.sendTelemetry(deviceIdStr, dto);
    }

    @Override
    public List<TelemetryDTO> getLatestTelemetry(String deviceCode, String sensorType, int limit) {
        LambdaQueryWrapper<SensorTelemetry> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SensorTelemetry::getDeviceCode, deviceCode)
               .eq(SensorTelemetry::getSensorType, sensorType)
               .orderByDesc(SensorTelemetry::getCreatedAt)
               .last("LIMIT " + limit);

        return convertToDTO(telemetryMapper.selectList(wrapper));
    }

    @Override
    public List<TelemetryDTO> getTelemetryByDevice(String deviceCode, int limit) {
        LambdaQueryWrapper<SensorTelemetry> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SensorTelemetry::getDeviceCode, deviceCode)
               .orderByDesc(SensorTelemetry::getCreatedAt)
               .last("LIMIT " + limit);

        return convertToDTO(telemetryMapper.selectList(wrapper));
    }

    private List<TelemetryDTO> convertToDTO(List<SensorTelemetry> entities) {
        List<TelemetryDTO> result = new ArrayList<>();
        for (SensorTelemetry e : entities) {
            TelemetryDTO dto = new TelemetryDTO();
            dto.setDeviceId(e.getDeviceId());
            dto.setDeviceCode(e.getDeviceCode());
            dto.setSensorType(e.getSensorType());
            dto.setQuality(e.getQuality());
            dto.setCreatedAt(e.getCreatedAt());
            try {
                dto.setSensorData(objectMapper.readValue(e.getSensorData(), new TypeReference<Map<String, Object>>() {}));
            } catch (Exception ex) {
                dto.setSensorData(Collections.<String, Object>singletonMap("raw", e.getSensorData()));
            }
            result.add(dto);
        }
        return result;
    }
}
