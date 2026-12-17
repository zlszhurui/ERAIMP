package com.eraimp.map.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.eraimp.common.exception.BusinessException;
import com.eraimp.common.result.PageResult;
import com.eraimp.map.convert.MapConvert;
import com.eraimp.map.dto.MapInfoDTO;
import com.eraimp.map.dto.MapPointDTO;
import com.eraimp.map.dto.MapQueryDTO;
import com.eraimp.map.entity.MapInfo;
import com.eraimp.map.entity.MapPoint;
import com.eraimp.map.mapper.MapInfoMapper;
import com.eraimp.map.mapper.MapPointMapper;
import com.eraimp.map.service.MapService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 地图服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MapServiceImpl implements MapService {

  private final MapInfoMapper mapInfoMapper;
  private final MapPointMapper mapPointMapper;
  private final MapConvert mapConvert;

  @Override
  public PageResult<MapInfoDTO> pageMaps(MapQueryDTO queryDTO) {
    Page<MapInfo> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

    LambdaQueryWrapper<MapInfo> wrapper = new LambdaQueryWrapper<>();
    wrapper.like(StringUtils.hasText(queryDTO.getMapName()),
            MapInfo::getMapName, queryDTO.getMapName())
        .eq(StringUtils.hasText(queryDTO.getStatus()),
            MapInfo::getStatus, queryDTO.getStatus())
        .eq(queryDTO.getDeviceId() != null,
            MapInfo::getDeviceId, queryDTO.getDeviceId())
        .orderByDesc(MapInfo::getCreatedAt);

    IPage<MapInfo> mapPage = mapInfoMapper.selectPage(page, wrapper);

    List<MapInfoDTO> dtoList = mapPage.getRecords().stream()
        .map(mapConvert::toDTO)
        .collect(Collectors.toList());

    return new PageResult<>(dtoList, mapPage.getTotal());
  }

  @Override
  public MapInfoDTO getMapById(Long id) {
    MapInfo mapInfo = mapInfoMapper.selectById(id);
    if (mapInfo == null) {
      throw new BusinessException(404, "地图不存在: " + id);
    }

    MapInfoDTO dto = mapConvert.toDTO(mapInfo);
    // 查询点位列表
    List<MapPointDTO> points = getMapPoints(id);
    dto.setPoints(points);

    return dto;
  }

  @Override
  public MapInfoDTO createMap(MapInfo mapInfo) {
    // 检查地图编码是否重复
    LambdaQueryWrapper<MapInfo> checkWrapper = new LambdaQueryWrapper<>();
    checkWrapper.eq(MapInfo::getMapCode, mapInfo.getMapCode());
    Long count = mapInfoMapper.selectCount(checkWrapper);
    if (count > 0) {
      throw new BusinessException(400, "地图编码已存在: " + mapInfo.getMapCode());
    }

    if (mapInfo.getStatus() == null) {
      mapInfo.setStatus("active");
    }
    if (mapInfo.getVersion() == null) {
      mapInfo.setVersion("1.0.0");
    }

    mapInfoMapper.insert(mapInfo);
    log.info("创建地图成功: mapCode={}", mapInfo.getMapCode());

    return mapConvert.toDTO(mapInfo);
  }

  @Override
  public MapInfoDTO updateMap(Long id, MapInfo mapInfo) {
    MapInfo existing = mapInfoMapper.selectById(id);
    if (existing == null) {
      throw new BusinessException(404, "地图不存在: " + id);
    }

    mapInfo.setId(id);
    mapInfoMapper.updateById(mapInfo);
    log.info("更新地图成功: id={}", id);

    MapInfo updated = mapInfoMapper.selectById(id);
    return mapConvert.toDTO(updated);
  }

  @Override
  public void deleteMap(Long id) {
    MapInfo existing = mapInfoMapper.selectById(id);
    if (existing == null) {
      throw new BusinessException(404, "地图不存在: " + id);
    }

    // 删除地图点位
    LambdaQueryWrapper<MapPoint> pointWrapper = new LambdaQueryWrapper<>();
    pointWrapper.eq(MapPoint::getMapId, id);
    mapPointMapper.delete(pointWrapper);

    // 逻辑删除地图
    mapInfoMapper.deleteById(id);
    log.info("删除地图成功: id={}", id);
  }

  @Override
  public Map<String, Object> syncMapToDevice(Long id) {
    MapInfo mapInfo = mapInfoMapper.selectById(id);
    if (mapInfo == null) {
      throw new BusinessException(404, "地图不存在: " + id);
    }

    // 模拟同步结果
    Map<String, Object> result = new HashMap<>();
    result.put("success", true);
    result.put("mapId", id);
    result.put("mapName", mapInfo.getMapName());
    result.put("version", mapInfo.getVersion());
    result.put("deviceId", mapInfo.getDeviceId());
    result.put("message", "地图同步指令已发送");
    result.put("syncTime", System.currentTimeMillis());

    log.info("地图同步到设备: mapId={}, deviceId={}", id, mapInfo.getDeviceId());

    return result;
  }

  @Override
  public List<MapPointDTO> getMapPoints(Long mapId) {
    LambdaQueryWrapper<MapPoint> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(MapPoint::getMapId, mapId)
        .orderByAsc(MapPoint::getPointCode);

    List<MapPoint> points = mapPointMapper.selectList(wrapper);

    return points.stream()
        .map(mapConvert::toPointDTO)
        .collect(Collectors.toList());
  }

  @Override
  public MapPointDTO addMapPoint(Long mapId, MapPoint point) {
    MapInfo mapInfo = mapInfoMapper.selectById(mapId);
    if (mapInfo == null) {
      throw new BusinessException(404, "地图不存在: " + mapId);
    }

    point.setMapId(mapId);
    mapPointMapper.insert(point);
    log.info("添加地图点位成功: mapId={}, pointCode={}", mapId, point.getPointCode());

    return mapConvert.toPointDTO(point);
  }
}
