package com.eraimp.map.service;

import java.util.List;
import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.map.dto.MapInfoDTO;
import com.eraimp.map.dto.MapPointDTO;
import com.eraimp.map.dto.MapQueryDTO;
import com.eraimp.map.entity.MapInfo;
import com.eraimp.map.entity.MapPoint;

/**
 * 地图服务接口
 */
public interface MapService {

  /**
   * 分页查询地图列表
   */
  PageResult<MapInfoDTO> pageMaps(MapQueryDTO queryDTO);

  /**
   * 根据ID查询地图详情（含点位）
   */
  MapInfoDTO getMapById(Long id);

  /**
   * 创建地图
   */
  MapInfoDTO createMap(MapInfo mapInfo);

  /**
   * 更新地图
   */
  MapInfoDTO updateMap(Long id, MapInfo mapInfo);

  /**
   * 删除地图
   */
  void deleteMap(Long id);

  /**
   * 同步地图到设备（返回模拟结果）
   */
  Map<String, Object> syncMapToDevice(Long id);

  /**
   * 获取地图点位列表
   */
  List<MapPointDTO> getMapPoints(Long mapId);

  /**
   * 添加地图点位
   */
  MapPointDTO addMapPoint(Long mapId, MapPoint point);
}
