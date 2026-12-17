package com.eraimp.device.service;

import java.util.Map;

/**
 * P1 轨迹查询服务
 */
public interface TrackService {

  /**
   * 查询设备某日轨迹
   *
   * @param deviceCode 设备编码
   * @param date       日期（yyyy-MM-dd），默认当天
   * @return geoMock TRACKS 结构：{mapName, points:[{t,x,y,soc,speed}], distanceM, durationMin}
   */
  Map<String, Object> getTrack(String deviceCode, String date);
}
