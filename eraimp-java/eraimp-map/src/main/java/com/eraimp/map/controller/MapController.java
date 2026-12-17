package com.eraimp.map.controller;

import java.util.List;
import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.map.dto.MapInfoDTO;
import com.eraimp.map.dto.MapPointDTO;
import com.eraimp.map.dto.MapQueryDTO;
import com.eraimp.map.entity.MapInfo;
import com.eraimp.map.entity.MapPoint;
import com.eraimp.map.service.MapService;

import lombok.RequiredArgsConstructor;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 地图服务控制器
 */
@RestController
@RequestMapping("/api/v1/maps")
@RequiredArgsConstructor
@Validated
public class MapController {

  private final MapService mapService;

  /**
   * 分页查询地图列表
   */
  @GetMapping
  public R<PageResult<MapInfoDTO>> pageMaps(MapQueryDTO queryDTO) {
    PageResult<MapInfoDTO> result = mapService.pageMaps(queryDTO);
    return R.ok(result);
  }

  /**
   * 查询地图详情（含点位）
   */
  @GetMapping("/{id}")
  public R<MapInfoDTO> getMapById(@PathVariable Long id) {
    MapInfoDTO dto = mapService.getMapById(id);
    return R.ok(dto);
  }

  /**
   * 创建地图
   */
  @PostMapping
  public R<MapInfoDTO> createMap(@RequestBody MapInfo mapInfo) {
    MapInfoDTO dto = mapService.createMap(mapInfo);
    return R.ok(dto);
  }

  /**
   * 更新地图
   */
  @PutMapping("/{id}")
  public R<MapInfoDTO> updateMap(@PathVariable Long id, @RequestBody MapInfo mapInfo) {
    MapInfoDTO dto = mapService.updateMap(id, mapInfo);
    return R.ok(dto);
  }

  /**
   * 删除地图
   */
  @DeleteMapping("/{id}")
  public R<Void> deleteMap(@PathVariable Long id) {
    mapService.deleteMap(id);
    return R.ok();
  }

  /**
   * 同步地图到设备（返回模拟结果）
   */
  @PostMapping("/{id}/sync")
  public R<Map<String, Object>> syncMapToDevice(@PathVariable Long id) {
    Map<String, Object> result = mapService.syncMapToDevice(id);
    return R.ok(result);
  }

  /**
   * 获取地图点位列表
   */
  @GetMapping("/{id}/points")
  public R<List<MapPointDTO>> getMapPoints(@PathVariable Long id) {
    List<MapPointDTO> points = mapService.getMapPoints(id);
    return R.ok(points);
  }

  /**
   * 添加地图点位
   */
  @PostMapping("/{id}/points")
  public R<MapPointDTO> addMapPoint(@PathVariable Long id, @RequestBody MapPoint point) {
    MapPointDTO dto = mapService.addMapPoint(id, point);
    return R.ok(dto);
  }
}
