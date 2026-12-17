package com.eraimp.device.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eraimp.common.exception.BusinessException;
import com.eraimp.common.result.PageResult;
import com.eraimp.device.entity.TrackPoint;
import com.eraimp.device.mapper.TrackPointMapper;
import com.eraimp.device.service.TrackService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * P1 轨迹查询服务实现
 * 返回结构对齐前端 geoMock TRACKS：{mapName, points, distanceM, durationMin}
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TrackServiceImpl implements TrackService {

  private static final DateTimeFormatter HOUR_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

  private final TrackPointMapper trackPointMapper;

  @Override
  public Map<String, Object> getTrack(String deviceCode, String date) {
    LocalDate day;
    if (StringUtils.hasText(date)) {
      day = LocalDate.parse(date);
    } else {
      day = LocalDate.now();
    }
    LocalDateTime start = day.atStartOfDay();
    LocalDateTime end = day.plusDays(1).atStartOfDay();

    List<TrackPoint> points = trackPointMapper.selectList(new LambdaQueryWrapper<TrackPoint>()
        .eq(TrackPoint::getDeviceCode, deviceCode)
        .ge(TrackPoint::getCreatedAt, start)
        .lt(TrackPoint::getCreatedAt, end)
        .orderByAsc(TrackPoint::getCreatedAt));

    Map<String, Object> result = new LinkedHashMap<>();
    List<Map<String, Object>> pointRows = new ArrayList<>();
    double distanceM = 0d;
    TrackPoint prev = null;
    String mapName = null;
    for (TrackPoint p : points) {
      if (mapName == null && p.getMapName() != null) {
        mapName = p.getMapName();
      }
      if (prev != null && p.getX() != null && prev.getX() != null) {
        distanceM += Math.hypot(p.getX().doubleValue() - prev.getX().doubleValue(),
            p.getY().doubleValue() - prev.getY().doubleValue());
      }
      Map<String, Object> row = new LinkedHashMap<>();
      row.put("t", p.getCreatedAt().format(HOUR_FMT));
      row.put("x", p.getX());
      row.put("y", p.getY());
      row.put("soc", p.getSoc());
      row.put("speed", p.getSpeed());
      pointRows.add(row);
      prev = p;
    }
    long durationMin = 0;
    if (!points.isEmpty()) {
      durationMin = java.time.Duration.between(points.get(0).getCreatedAt(),
          points.get(points.size() - 1).getCreatedAt()).toMinutes();
    }
    result.put("mapName", mapName);
    result.put("points", pointRows);
    result.put("distanceM", BigDecimal.valueOf(distanceM).setScale(1, RoundingMode.HALF_UP));
    result.put("durationMin", durationMin);
    return result;
  }
}
