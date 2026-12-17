package com.eraimp.device.dto.response;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class TelemetryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long deviceId;
    private String deviceCode;
    private String sensorType;
    private Map<String, Object> sensorData;
    private String quality;
    private LocalDateTime createdAt;
}
