package com.eraimp.map.controller;

import java.util.List;
import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.map.service.OrchestrateService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 任务编排控制器
 * 路径与前端 src/api/biz/orchestrate/*.js 一致
 */
@RestController
@RequestMapping("/api/v1/orchestrate")
@RequiredArgsConstructor
public class OrchestrateController {

  private final OrchestrateService orchestrateService;

  // ==================== 地图 ====================

  @GetMapping("/maps")
  public R<PageResult<Map<String, Object>>> pageMaps(@RequestParam Map<String, String> params) {
    return R.ok(orchestrateService.pageMaps(params));
  }

  @GetMapping("/maps/{id}")
  public R<Map<String, Object>> getMap(@PathVariable Long id) {
    return R.ok(orchestrateService.getMapById(id));
  }

  @PostMapping("/maps")
  public R<Map<String, Object>> createMap(@RequestBody Map<String, Object> body) {
    return R.ok(orchestrateService.createMap(body));
  }

  @PutMapping("/maps/{id}")
  public R<Map<String, Object>> updateMap(@PathVariable Long id, @RequestBody Map<String, Object> body) {
    return R.ok(orchestrateService.updateMap(id, body));
  }

  @DeleteMapping("/maps/{id}")
  public R<Void> deleteMap(@PathVariable Long id) {
    orchestrateService.deleteMap(id);
    return R.ok();
  }

  // ==================== 区域 ====================

  @GetMapping("/zones")
  public R<PageResult<Map<String, Object>>> pageZones(@RequestParam Map<String, String> params) {
    return R.ok(orchestrateService.pageZones(params));
  }

  @GetMapping("/maps/{mapId}/zones")
  public R<List<Map<String, Object>>> listZonesByMap(@PathVariable Long mapId) {
    return R.ok(orchestrateService.listZonesByMap(mapId));
  }

  @PostMapping("/zones")
  public R<Map<String, Object>> createZone(@RequestBody Map<String, Object> body) {
    return R.ok(orchestrateService.createZone(body));
  }

  @PutMapping("/zones/{id}")
  public R<Map<String, Object>> updateZone(@PathVariable Long id, @RequestBody Map<String, Object> body) {
    return R.ok(orchestrateService.updateZone(id, body));
  }

  @DeleteMapping("/zones/{id}")
  public R<Void> deleteZone(@PathVariable Long id) {
    orchestrateService.deleteZone(id);
    return R.ok();
  }

  // ==================== 导航点 ====================

  @GetMapping("/navpoints")
  public R<PageResult<Map<String, Object>>> pageNavpoints(@RequestParam Map<String, String> params) {
    return R.ok(orchestrateService.pageNavpoints(params));
  }

  @PostMapping("/navpoints")
  public R<Map<String, Object>> createNavpoint(@RequestBody Map<String, Object> body) {
    return R.ok(orchestrateService.createNavpoint(body));
  }

  @PutMapping("/navpoints/{id}")
  public R<Map<String, Object>> updateNavpoint(@PathVariable Long id, @RequestBody Map<String, Object> body) {
    return R.ok(orchestrateService.updateNavpoint(id, body));
  }

  @DeleteMapping("/navpoints/{id}")
  public R<Void> deleteNavpoint(@PathVariable Long id) {
    orchestrateService.deleteNavpoint(id);
    return R.ok();
  }

  // ==================== 业务对象 ====================

  @GetMapping("/bizobjs")
  public R<PageResult<Map<String, Object>>> pageBizobjs(@RequestParam Map<String, String> params) {
    return R.ok(orchestrateService.pageBizobjs(params));
  }

  @PostMapping("/bizobjs")
  public R<Map<String, Object>> createBizobj(@RequestBody Map<String, Object> body) {
    return R.ok(orchestrateService.createBizobj(body));
  }

  @PutMapping("/bizobjs/{id}")
  public R<Map<String, Object>> updateBizobj(@PathVariable Long id, @RequestBody Map<String, Object> body) {
    return R.ok(orchestrateService.updateBizobj(id, body));
  }

  @DeleteMapping("/bizobjs/{id}")
  public R<Void> deleteBizobj(@PathVariable Long id) {
    orchestrateService.deleteBizobj(id);
    return R.ok();
  }

  // ==================== 作业动作 ====================

  @GetMapping("/skills")
  public R<PageResult<Map<String, Object>>> pageSkills(@RequestParam Map<String, String> params) {
    return R.ok(orchestrateService.pageSkills(params));
  }

  @PostMapping("/skills")
  public R<Map<String, Object>> createSkill(@RequestBody Map<String, Object> body) {
    return R.ok(orchestrateService.createSkill(body));
  }

  @PutMapping("/skills/{id}")
  public R<Map<String, Object>> updateSkill(@PathVariable Long id, @RequestBody Map<String, Object> body) {
    return R.ok(orchestrateService.updateSkill(id, body));
  }

  @DeleteMapping("/skills/{id}")
  public R<Void> deleteSkill(@PathVariable Long id) {
    orchestrateService.deleteSkill(id);
    return R.ok();
  }

  // ==================== 路线 ====================

  @GetMapping("/routes")
  public R<PageResult<Map<String, Object>>> pageRoutes(@RequestParam Map<String, String> params) {
    return R.ok(orchestrateService.pageRoutes(params));
  }

  @GetMapping("/routes/{id}")
  public R<Map<String, Object>> getRouteDetail(@PathVariable Long id) {
    return R.ok(orchestrateService.getRouteDetail(id));
  }

  @PostMapping("/routes")
  public R<Map<String, Object>> createRoute(@RequestBody Map<String, Object> body) {
    return R.ok(orchestrateService.createRoute(body));
  }

  @PutMapping("/routes/{id}")
  public R<Map<String, Object>> updateRoute(@PathVariable Long id, @RequestBody Map<String, Object> body) {
    return R.ok(orchestrateService.updateRoute(id, body));
  }

  @DeleteMapping("/routes/{id}")
  public R<Void> deleteRoute(@PathVariable Long id) {
    orchestrateService.deleteRoute(id);
    return R.ok();
  }

  // ==================== 机器人地图同步 ====================

  @GetMapping("/robots/{deviceId}/maps")
  public R<List<Map<String, Object>>> getRobotMaps(@PathVariable String deviceId) {
    return R.ok(orchestrateService.getRobotMaps(deviceId));
  }

  @PostMapping("/maps/sync")
  public R<Map<String, Object>> syncMaps(@RequestBody Map<String, Object> body) {
    return R.ok(orchestrateService.syncRobotMaps(body));
  }
}
