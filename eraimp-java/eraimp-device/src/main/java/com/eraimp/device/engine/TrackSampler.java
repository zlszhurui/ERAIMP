package com.eraimp.device.engine;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.eraimp.device.entity.TrackPoint;
import com.eraimp.device.mapper.TrackPointMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

/**
 * P1 轨迹采样器
 * pose 遥测 → 按位移/时间阈值采样落库 biz_track_point
 * 采样条件：距上次采样位移 > 0.3m 或时间间隔 > 30s
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TrackSampler {

  /** 位移采样阈值（米） */
  private static final double DISTANCE_THRESHOLD = 0.3d;
  /** 时间采样阈值（秒） */
  private static final long TIME_THRESHOLD_SECONDS = 30L;

  private final TrackPointMapper trackPointMapper;
  private final ObjectMapper objectMapper;

  /** 设备上次采样状态缓存 */
  private final Map<String, LastSample> lastSamples = new ConcurrentHashMap<>();

  /** 上次采样点 */
  private static class LastSample {
    final double x;
    final double y;
    final LocalDateTime time;

    LastSample(double x, double y, LocalDateTime time) {
      this.x = x;
      this.y = y;
      this.time = time;
    }
  }

  /**
   * 处理 pose 遥测：满足采样条件则写入轨迹点
   *
   * @param deviceCode 设备编码
   * @param data       pose 遥测JSON：{x, y, theta, soc, speed, mapName}
   */
  public void onPose(String deviceCode, JsonNode data) {
    try {
      if (data == null || !data.has("x") || !data.has("y")) {
        return;
      }
      double x = data.get("x").asDouble();
      double y = data.get("y").asDouble();
      LocalDateTime now = LocalDateTime.now();

      LastSample last = lastSamples.get(deviceCode);
      if (last != null) {
        double dist = Math.hypot(x - last.x, y - last.y);
        long seconds = Duration.between(last.time, now).getSeconds();
        if (dist <= DISTANCE_THRESHOLD && seconds <= TIME_THRESHOLD_SECONDS) {
          return; // 未达采样阈值，跳过
        }
      }

      TrackPoint point = new TrackPoint();
      point.setDeviceCode(deviceCode);
      point.setX(BigDecimal.valueOf(x));
      point.setY(BigDecimal.valueOf(y));
      if (data.has("soc") && !data.get("soc").isNull()) {
        point.setSoc((int) Math.round(data.get("soc").asDouble()));
      }
      if (data.has("speed") && !data.get("speed").isNull()) {
        point.setSpeed(BigDecimal.valueOf(data.get("speed").asDouble()));
      }
      if (data.has("mapName") && !data.get("mapName").isNull()) {
        point.setMapName(data.get("mapName").asText());
      }
      point.setCreatedAt(now);
      trackPointMapper.insert(point);
      lastSamples.put(deviceCode, new LastSample(x, y, now));
      log.debug("轨迹采样落库: deviceCode={}, x={}, y={}", deviceCode, x, y);
    } catch (Exception e) {
      log.warn("轨迹采样失败: deviceCode={}, error={}", deviceCode, e.getMessage());
    }
  }
}
