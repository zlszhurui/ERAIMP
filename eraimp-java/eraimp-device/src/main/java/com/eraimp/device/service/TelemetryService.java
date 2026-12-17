package com.eraimp.device.service;

import com.eraimp.device.dto.response.TelemetryDTO;

import java.util.List;

public interface TelemetryService {

    void saveTelemetry(String deviceCode, String sensorType, String sensorDataJson);

    List<TelemetryDTO> getLatestTelemetry(String deviceCode, String sensorType, int limit);

    List<TelemetryDTO> getTelemetryByDevice(String deviceCode, int limit);
}
