package com.eraimp.device.controller;

import com.eraimp.common.result.R;
import com.eraimp.device.dto.response.TelemetryDTO;
import com.eraimp.device.listener.TelemetryListener;
import com.eraimp.device.service.TelemetryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
public class TelemetryController {

    private final TelemetryService telemetryService;
    private final TelemetryListener telemetryListener;

    @GetMapping("/{deviceCode}/telemetry")
    public R<List<TelemetryDTO>> getTelemetry(
            @PathVariable String deviceCode,
            @RequestParam(defaultValue = "20") int limit) {
        return R.ok(telemetryService.getTelemetryByDevice(deviceCode, limit));
    }

    @GetMapping("/{deviceCode}/telemetry/{sensorType}")
    public R<List<TelemetryDTO>> getTelemetryByType(
            @PathVariable String deviceCode,
            @PathVariable String sensorType,
            @RequestParam(defaultValue = "50") int limit) {
        return R.ok(telemetryService.getLatestTelemetry(deviceCode, sensorType, limit));
    }

    @PostMapping("/telemetry")
    public R<Void> receiveTelemetry(@RequestBody Map<String, Object> body) {
        String deviceCode = (String) body.get("deviceCode");
        String sensorType = (String) body.get("sensorType");
        String sensorData = body.get("sensorData").toString();
        if (deviceCode == null || sensorType == null) {
            return R.fail("deviceCode and sensorType are required");
        }
        telemetryListener.onTelemetry(deviceCode, sensorType, sensorData);
        return R.ok();
    }
}
