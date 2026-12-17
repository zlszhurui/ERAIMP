package com.eraimp.map.service;

import java.util.List;
import java.util.Map;

import com.eraimp.common.result.PageResult;

/**
 * 任务编排服务：地图/区域/导航点/业务对象/作业动作/路线/机器人地图同步
 */
public interface OrchestrateService {

  // ===== 地图 =====
  PageResult<Map<String, Object>> pageMaps(Map<String, String> params);

  Map<String, Object> getMapById(Long id);

  Map<String, Object> createMap(Map<String, Object> body);

  Map<String, Object> updateMap(Long id, Map<String, Object> body);

  void deleteMap(Long id);

  // ===== 区域 =====
  PageResult<Map<String, Object>> pageZones(Map<String, String> params);

  List<Map<String, Object>> listZonesByMap(Long mapId);

  Map<String, Object> createZone(Map<String, Object> body);

  Map<String, Object> updateZone(Long id, Map<String, Object> body);

  void deleteZone(Long id);

  // ===== 导航点 =====
  PageResult<Map<String, Object>> pageNavpoints(Map<String, String> params);

  Map<String, Object> createNavpoint(Map<String, Object> body);

  Map<String, Object> updateNavpoint(Long id, Map<String, Object> body);

  void deleteNavpoint(Long id);

  // ===== 业务对象 =====
  PageResult<Map<String, Object>> pageBizobjs(Map<String, String> params);

  Map<String, Object> createBizobj(Map<String, Object> body);

  Map<String, Object> updateBizobj(Long id, Map<String, Object> body);

  void deleteBizobj(Long id);

  // ===== 作业动作 =====
  PageResult<Map<String, Object>> pageSkills(Map<String, String> params);

  Map<String, Object> createSkill(Map<String, Object> body);

  Map<String, Object> updateSkill(Long id, Map<String, Object> body);

  void deleteSkill(Long id);

  // ===== 路线 =====
  PageResult<Map<String, Object>> pageRoutes(Map<String, String> params);

  Map<String, Object> getRouteDetail(Long id);

  Map<String, Object> createRoute(Map<String, Object> body);

  Map<String, Object> updateRoute(Long id, Map<String, Object> body);

  void deleteRoute(Long id);

  // ===== 机器人地图同步 =====
  List<Map<String, Object>> getRobotMaps(String deviceId);

  Map<String, Object> syncRobotMaps(Map<String, Object> body);
}
