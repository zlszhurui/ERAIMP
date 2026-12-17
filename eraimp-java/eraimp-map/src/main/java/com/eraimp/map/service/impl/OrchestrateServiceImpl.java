package com.eraimp.map.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eraimp.common.exception.BusinessException;
import com.eraimp.common.result.PageResult;
import com.eraimp.map.entity.OrchestrateBizobj;
import com.eraimp.map.entity.OrchestrateMap;
import com.eraimp.map.entity.OrchestrateNavpoint;
import com.eraimp.map.entity.OrchestrateRoute;
import com.eraimp.map.entity.OrchestrateRouteNode;
import com.eraimp.map.entity.OrchestrateSkill;
import com.eraimp.map.entity.OrchestrateZone;
import com.eraimp.map.entity.RobotMap;
import com.eraimp.map.mapper.OrchestrateBizobjMapper;
import com.eraimp.map.mapper.OrchestrateMapMapper;
import com.eraimp.map.mapper.OrchestrateNavpointMapper;
import com.eraimp.map.mapper.OrchestrateRouteMapper;
import com.eraimp.map.mapper.OrchestrateRouteNodeMapper;
import com.eraimp.map.mapper.OrchestrateSkillMapper;
import com.eraimp.map.mapper.OrchestrateZoneMapper;
import com.eraimp.map.mapper.RobotMapMapper;
import com.eraimp.map.service.OrchestrateService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 任务编排服务实现
 * 返回字段与前端 orchestrateMock.js 严格一致
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrchestrateServiceImpl implements OrchestrateService {

  private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private static final Map<String, String> ZONE_TYPE_LABEL = new HashMap<>();
  private static final Map<String, String> POI_TYPE_LABEL = new HashMap<>();
  private static final Map<String, String> OBJ_TYPE_LABEL = new HashMap<>();
  private static final Map<String, String> SKILL_TYPE_LABEL = new HashMap<>();
  private static final Map<String, String> ROUTE_TYPE_LABEL = new HashMap<>();

  static {
    ZONE_TYPE_LABEL.put("normal", "通行区");
    ZONE_TYPE_LABEL.put("forbid", "禁区");
    ZONE_TYPE_LABEL.put("charge", "充电区");
    ZONE_TYPE_LABEL.put("priority", "优先调度区");
    POI_TYPE_LABEL.put("waypoint", "途经点");
    POI_TYPE_LABEL.put("goal", "作业点");
    POI_TYPE_LABEL.put("dock", "充电桩");
    OBJ_TYPE_LABEL.put("cabinet", "机柜");
    OBJ_TYPE_LABEL.put("workstation", "工位");
    OBJ_TYPE_LABEL.put("dock", "充电桩");
    OBJ_TYPE_LABEL.put("reception", "登记点");
    OBJ_TYPE_LABEL.put("other", "其他");
    SKILL_TYPE_LABEL.put("photo", "拍照");
    SKILL_TYPE_LABEL.put("thermo", "测温");
    SKILL_TYPE_LABEL.put("meter", "读表");
    SKILL_TYPE_LABEL.put("tts", "播报");
    SKILL_TYPE_LABEL.put("wait", "等待");
    SKILL_TYPE_LABEL.put("grab", "抓取");
    ROUTE_TYPE_LABEL.put("patrol", "巡检");
    ROUTE_TYPE_LABEL.put("delivery", "配送");
    ROUTE_TYPE_LABEL.put("escort", "引导");
    ROUTE_TYPE_LABEL.put("return", "回充");
    ROUTE_TYPE_LABEL.put("custom", "自定义");
  }

  private final OrchestrateMapMapper mapMapper;
  private final OrchestrateZoneMapper zoneMapper;
  private final OrchestrateNavpointMapper navpointMapper;
  private final OrchestrateBizobjMapper bizobjMapper;
  private final OrchestrateSkillMapper skillMapper;
  private final OrchestrateRouteMapper routeMapper;
  private final OrchestrateRouteNodeMapper routeNodeMapper;
  private final RobotMapMapper robotMapMapper;
  private final ObjectMapper objectMapper;

  // ==================== 通用工具 ====================

  private int pageNum(Map<String, String> params) {
    try {
      return params.get("pageNum") != null ? Integer.parseInt(params.get("pageNum")) : 1;
    } catch (NumberFormatException e) {
      return 1;
    }
  }

  private int pageSize(Map<String, String> params) {
    try {
      return params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize")) : 10;
    } catch (NumberFormatException e) {
      return 10;
    }
  }

  private String str(Map<String, Object> body, String key) {
    Object v = body.get(key);
    return v == null ? null : v.toString();
  }

  private Long lng(Map<String, Object> body, String key) {
    Object v = body.get(key);
    if (v == null || "".equals(v.toString())) {
      return null;
    }
    try {
      return Long.valueOf(v.toString());
    } catch (NumberFormatException e) {
      return null;
    }
  }

  private BigDecimal dec(Map<String, Object> body, String key) {
    Object v = body.get(key);
    if (v == null || "".equals(v.toString())) {
      return null;
    }
    try {
      return new BigDecimal(v.toString());
    } catch (NumberFormatException e) {
      return null;
    }
  }

  private String fmt(LocalDateTime t) {
    return t == null ? null : t.format(TS);
  }

  /** mapId → mapName 缓存 */
  private Map<Long, String> mapNameCache() {
    return mapMapper.selectList(new LambdaQueryWrapper<OrchestrateMap>())
        .stream().collect(Collectors.toMap(OrchestrateMap::getMapId, OrchestrateMap::getMapName, (a, b) -> a));
  }

  private Map<Long, String> zoneNameCache() {
    return zoneMapper.selectList(new LambdaQueryWrapper<OrchestrateZone>())
        .stream().collect(Collectors.toMap(OrchestrateZone::getZoneId, OrchestrateZone::getZoneName, (a, b) -> a));
  }

  private Map<Long, OrchestrateNavpoint> navCache() {
    return navpointMapper.selectList(new LambdaQueryWrapper<OrchestrateNavpoint>())
        .stream().collect(Collectors.toMap(OrchestrateNavpoint::getNavId, n -> n, (a, b) -> a));
  }

  // ==================== 地图 ====================

  @Override
  public PageResult<Map<String, Object>> pageMaps(Map<String, String> params) {
    Page<OrchestrateMap> page = new Page<>(pageNum(params), pageSize(params));
    LambdaQueryWrapper<OrchestrateMap> wrapper = new LambdaQueryWrapper<>();
    String kw = params.get("keyword");
    if (StringUtils.hasText(kw)) {
      wrapper.and(w -> w.like(OrchestrateMap::getMapName, kw).or().like(OrchestrateMap::getScene, kw));
    }
    if (StringUtils.hasText(params.get("scene"))) {
      wrapper.eq(OrchestrateMap::getScene, params.get("scene"));
    }
    wrapper.orderByAsc(OrchestrateMap::getMapId);
    Page<OrchestrateMap> result = mapMapper.selectPage(page, wrapper);
    List<Map<String, Object>> rows = result.getRecords().stream().map(this::toMapRow).collect(Collectors.toList());
    return new PageResult<>(rows, result.getTotal());
  }

  private Map<String, Object> toMapRow(OrchestrateMap m) {
    Map<String, Object> row = new LinkedHashMap<>();
    row.put("mapId", m.getMapId());
    row.put("mapName", m.getMapName());
    row.put("scene", m.getScene());
    row.put("resolution", m.getResolution());
    row.put("originX", m.getOriginX());
    row.put("originY", m.getOriginY());
    row.put("originTheta", m.getOriginTheta());
    row.put("gridWidth", m.getGridWidth());
    row.put("gridHeight", m.getGridHeight());
    row.put("versionNo", m.getVersionNo());
    row.put("versionNote", m.getVersionNote());
    row.put("createTime", fmt(m.getCreatedAt()));
    return row;
  }

  @Override
  public Map<String, Object> getMapById(Long id) {
    OrchestrateMap m = mapMapper.selectById(id);
    if (m == null) {
      throw new BusinessException(404, "地图不存在: " + id);
    }
    Map<String, Object> row = toMapRow(m);
    row.put("navpoints", navpointMapper.selectList(
        new LambdaQueryWrapper<OrchestrateNavpoint>().eq(OrchestrateNavpoint::getMapId, id))
        .stream().map(n -> toNavRow(n, mapNameCache().get(n.getMapId()),
            zoneNameCache().get(n.getZoneId()))).collect(Collectors.toList()));
    return row;
  }

  @Override
  public Map<String, Object> createMap(Map<String, Object> body) {
    OrchestrateMap m = new OrchestrateMap();
    m.setMapName(str(body, "mapName"));
    m.setScene(str(body, "scene"));
    m.setResolution(dec(body, "resolution"));
    m.setOriginX(dec(body, "originX"));
    m.setOriginY(dec(body, "originY"));
    m.setOriginTheta(dec(body, "originTheta"));
    m.setGridWidth(body.get("gridWidth") == null ? null : Integer.valueOf(body.get("gridWidth").toString()));
    m.setGridHeight(body.get("gridHeight") == null ? null : Integer.valueOf(body.get("gridHeight").toString()));
    m.setVersionNo(str(body, "versionNo"));
    m.setVersionNote(str(body, "versionNote"));
    m.setCreatedAt(LocalDateTime.now());
    mapMapper.insert(m);
    return toMapRow(m);
  }

  @Override
  public Map<String, Object> updateMap(Long id, Map<String, Object> body) {
    OrchestrateMap m = mapMapper.selectById(id);
    if (m == null) {
      throw new BusinessException(404, "地图不存在: " + id);
    }
    if (body.containsKey("mapName")) { m.setMapName(str(body, "mapName")); }
    if (body.containsKey("scene")) { m.setScene(str(body, "scene")); }
    if (body.containsKey("resolution")) { m.setResolution(dec(body, "resolution")); }
    if (body.containsKey("originX")) { m.setOriginX(dec(body, "originX")); }
    if (body.containsKey("originY")) { m.setOriginY(dec(body, "originY")); }
    if (body.containsKey("originTheta")) { m.setOriginTheta(dec(body, "originTheta")); }
    if (body.containsKey("gridWidth") && body.get("gridWidth") != null) { m.setGridWidth(Integer.valueOf(body.get("gridWidth").toString())); }
    if (body.containsKey("gridHeight") && body.get("gridHeight") != null) { m.setGridHeight(Integer.valueOf(body.get("gridHeight").toString())); }
    if (body.containsKey("versionNo")) { m.setVersionNo(str(body, "versionNo")); }
    if (body.containsKey("versionNote")) { m.setVersionNote(str(body, "versionNote")); }
    mapMapper.updateById(m);
    return toMapRow(m);
  }

  @Override
  public void deleteMap(Long id) {
    mapMapper.deleteById(id);
    // 级联逻辑删除关联区域与导航点
    zoneMapper.selectList(new LambdaQueryWrapper<OrchestrateZone>().eq(OrchestrateZone::getMapId, id))
        .forEach(z -> zoneMapper.deleteById(z.getZoneId()));
    navpointMapper.selectList(new LambdaQueryWrapper<OrchestrateNavpoint>().eq(OrchestrateNavpoint::getMapId, id))
        .forEach(n -> navpointMapper.deleteById(n.getNavId()));
  }

  // ==================== 区域 ====================

  @Override
  public PageResult<Map<String, Object>> pageZones(Map<String, String> params) {
    Page<OrchestrateZone> page = new Page<>(pageNum(params), pageSize(params));
    LambdaQueryWrapper<OrchestrateZone> wrapper = new LambdaQueryWrapper<>();
    String kw = params.get("keyword");
    if (StringUtils.hasText(kw)) {
      wrapper.like(OrchestrateZone::getZoneName, kw);
    }
    if (StringUtils.hasText(params.get("mapId"))) {
      wrapper.eq(OrchestrateZone::getMapId, Long.valueOf(params.get("mapId")));
    }
    if (StringUtils.hasText(params.get("zoneType"))) {
      wrapper.eq(OrchestrateZone::getZoneType, params.get("zoneType"));
    }
    wrapper.orderByAsc(OrchestrateZone::getZoneId);
    Page<OrchestrateZone> result = zoneMapper.selectPage(page, wrapper);
    Map<Long, String> names = mapNameCache();
    List<Map<String, Object>> rows = result.getRecords().stream()
        .map(z -> toZoneRow(z, names.get(z.getMapId()))).collect(Collectors.toList());
    return new PageResult<>(rows, result.getTotal());
  }

  private Map<String, Object> toZoneRow(OrchestrateZone z, String mapName) {
    Map<String, Object> row = new LinkedHashMap<>();
    row.put("zoneId", z.getZoneId());
    row.put("mapId", z.getMapId());
    row.put("mapName", mapName);
    row.put("zoneName", z.getZoneName());
    row.put("zoneType", z.getZoneType());
    row.put("zoneTypeLabel", ZONE_TYPE_LABEL.getOrDefault(z.getZoneType(), z.getZoneType()));
    row.put("xCoord", z.getXCoord());
    row.put("yCoord", z.getYCoord());
    row.put("width", z.getWidth());
    row.put("height", z.getHeight());
    row.put("createTime", fmt(z.getCreatedAt()));
    return row;
  }

  @Override
  public List<Map<String, Object>> listZonesByMap(Long mapId) {
    Map<Long, String> names = mapNameCache();
    return zoneMapper.selectList(new LambdaQueryWrapper<OrchestrateZone>()
        .eq(OrchestrateZone::getMapId, mapId).orderByAsc(OrchestrateZone::getZoneId))
        .stream().map(z -> toZoneRow(z, names.get(mapId))).collect(Collectors.toList());
  }

  @Override
  public Map<String, Object> createZone(Map<String, Object> body) {
    OrchestrateZone z = new OrchestrateZone();
    applyZone(z, body);
    z.setCreatedAt(LocalDateTime.now());
    zoneMapper.insert(z);
    return toZoneRow(z, mapNameCache().get(z.getMapId()));
  }

  private void applyZone(OrchestrateZone z, Map<String, Object> body) {
    z.setMapId(lng(body, "mapId"));
    z.setZoneName(str(body, "zoneName"));
    z.setZoneType(str(body, "zoneType") == null ? "normal" : str(body, "zoneType"));
    z.setXCoord(dec(body, "xCoord"));
    z.setYCoord(dec(body, "yCoord"));
    z.setWidth(dec(body, "width"));
    z.setHeight(dec(body, "height"));
  }

  @Override
  public Map<String, Object> updateZone(Long id, Map<String, Object> body) {
    OrchestrateZone z = zoneMapper.selectById(id);
    if (z == null) {
      throw new BusinessException(404, "区域不存在: " + id);
    }
    applyZone(z, body);
    zoneMapper.updateById(z);
    return toZoneRow(z, mapNameCache().get(z.getMapId()));
  }

  @Override
  public void deleteZone(Long id) {
    zoneMapper.deleteById(id);
  }

  // ==================== 导航点 ====================

  @Override
  public PageResult<Map<String, Object>> pageNavpoints(Map<String, String> params) {
    Page<OrchestrateNavpoint> page = new Page<>(pageNum(params), pageSize(params));
    LambdaQueryWrapper<OrchestrateNavpoint> wrapper = new LambdaQueryWrapper<>();
    String kw = params.get("keyword");
    if (StringUtils.hasText(kw)) {
      wrapper.and(w -> w.like(OrchestrateNavpoint::getNavCode, kw).or().like(OrchestrateNavpoint::getNavName, kw));
    }
    if (StringUtils.hasText(params.get("mapId"))) {
      wrapper.eq(OrchestrateNavpoint::getMapId, Long.valueOf(params.get("mapId")));
    }
    if (StringUtils.hasText(params.get("zoneId"))) {
      wrapper.eq(OrchestrateNavpoint::getZoneId, Long.valueOf(params.get("zoneId")));
    }
    if (StringUtils.hasText(params.get("poiType"))) {
      wrapper.eq(OrchestrateNavpoint::getPoiType, params.get("poiType"));
    }
    wrapper.orderByAsc(OrchestrateNavpoint::getNavId);
    Page<OrchestrateNavpoint> result = navpointMapper.selectPage(page, wrapper);
    Map<Long, String> mapNames = mapNameCache();
    Map<Long, String> zoneNames = zoneNameCache();
    List<Map<String, Object>> rows = result.getRecords().stream()
        .map(n -> toNavRow(n, mapNames.get(n.getMapId()), zoneNames.get(n.getZoneId())))
        .collect(Collectors.toList());
    return new PageResult<>(rows, result.getTotal());
  }

  private Map<String, Object> toNavRow(OrchestrateNavpoint n, String mapName, String zoneName) {
    Map<String, Object> row = new LinkedHashMap<>();
    row.put("navId", n.getNavId());
    row.put("mapId", n.getMapId());
    row.put("mapName", mapName);
    row.put("zoneId", n.getZoneId());
    row.put("zoneName", zoneName == null ? "—" : zoneName);
    row.put("navCode", n.getNavCode());
    row.put("navName", n.getNavName());
    row.put("xCoord", n.getXCoord());
    row.put("yCoord", n.getYCoord());
    row.put("theta", n.getTheta());
    row.put("poiType", n.getPoiType());
    row.put("poiTypeLabel", POI_TYPE_LABEL.getOrDefault(n.getPoiType(), n.getPoiType()));
    return row;
  }

  private void applyNav(OrchestrateNavpoint n, Map<String, Object> body) {
    n.setMapId(lng(body, "mapId"));
    n.setZoneId(lng(body, "zoneId"));
    n.setNavCode(str(body, "navCode"));
    n.setNavName(str(body, "navName"));
    n.setXCoord(dec(body, "xCoord"));
    n.setYCoord(dec(body, "yCoord"));
    n.setTheta(dec(body, "theta"));
    n.setPoiType(str(body, "poiType") == null ? "waypoint" : str(body, "poiType"));
  }

  @Override
  public Map<String, Object> createNavpoint(Map<String, Object> body) {
    OrchestrateNavpoint n = new OrchestrateNavpoint();
    applyNav(n, body);
    n.setCreatedAt(LocalDateTime.now());
    navpointMapper.insert(n);
    return toNavRow(n, mapNameCache().get(n.getMapId()), zoneNameCache().get(n.getZoneId()));
  }

  @Override
  public Map<String, Object> updateNavpoint(Long id, Map<String, Object> body) {
    OrchestrateNavpoint n = navpointMapper.selectById(id);
    if (n == null) {
      throw new BusinessException(404, "导航点不存在: " + id);
    }
    applyNav(n, body);
    navpointMapper.updateById(n);
    return toNavRow(n, mapNameCache().get(n.getMapId()), zoneNameCache().get(n.getZoneId()));
  }

  @Override
  public void deleteNavpoint(Long id) {
    navpointMapper.deleteById(id);
  }

  // ==================== 业务对象 ====================

  @Override
  public PageResult<Map<String, Object>> pageBizobjs(Map<String, String> params) {
    Page<OrchestrateBizobj> page = new Page<>(pageNum(params), pageSize(params));
    LambdaQueryWrapper<OrchestrateBizobj> wrapper = new LambdaQueryWrapper<>();
    String kw = params.get("keyword");
    if (StringUtils.hasText(kw)) {
      wrapper.and(w -> w.like(OrchestrateBizobj::getObjCode, kw)
          .or().like(OrchestrateBizobj::getObjName, kw).or().like(OrchestrateBizobj::getRemark, kw));
    }
    if (StringUtils.hasText(params.get("navId"))) {
      wrapper.eq(OrchestrateBizobj::getNavId, Long.valueOf(params.get("navId")));
    }
    if (StringUtils.hasText(params.get("objType"))) {
      wrapper.eq(OrchestrateBizobj::getObjType, params.get("objType"));
    }
    wrapper.orderByAsc(OrchestrateBizobj::getBizId);
    Page<OrchestrateBizobj> result = bizobjMapper.selectPage(page, wrapper);
    Map<Long, OrchestrateNavpoint> navs = navCache();
    List<Map<String, Object>> rows = result.getRecords().stream()
        .map(b -> toBizobjRow(b, navs.get(b.getNavId()))).collect(Collectors.toList());
    return new PageResult<>(rows, result.getTotal());
  }

  private Map<String, Object> toBizobjRow(OrchestrateBizobj b, OrchestrateNavpoint n) {
    Map<String, Object> row = new LinkedHashMap<>();
    row.put("bizId", b.getBizId());
    row.put("navId", b.getNavId());
    row.put("navName", n == null ? "—" : n.getNavName());
    row.put("objCode", b.getObjCode());
    row.put("objName", b.getObjName());
    row.put("objType", b.getObjType());
    row.put("objTypeLabel", OBJ_TYPE_LABEL.getOrDefault(b.getObjType(), b.getObjType()));
    row.put("remark", b.getRemark());
    return row;
  }

  @Override
  public Map<String, Object> createBizobj(Map<String, Object> body) {
    OrchestrateBizobj b = new OrchestrateBizobj();
    applyBizobj(b, body);
    b.setCreatedAt(LocalDateTime.now());
    bizobjMapper.insert(b);
    return toBizobjRow(b, navCache().get(b.getNavId()));
  }

  private void applyBizobj(OrchestrateBizobj b, Map<String, Object> body) {
    b.setNavId(lng(body, "navId"));
    b.setObjCode(str(body, "objCode"));
    b.setObjName(str(body, "objName"));
    b.setObjType(str(body, "objType") == null ? "other" : str(body, "objType"));
    b.setRemark(str(body, "remark"));
  }

  @Override
  public Map<String, Object> updateBizobj(Long id, Map<String, Object> body) {
    OrchestrateBizobj b = bizobjMapper.selectById(id);
    if (b == null) {
      throw new BusinessException(404, "业务对象不存在: " + id);
    }
    applyBizobj(b, body);
    bizobjMapper.updateById(b);
    return toBizobjRow(b, navCache().get(b.getNavId()));
  }

  @Override
  public void deleteBizobj(Long id) {
    bizobjMapper.deleteById(id);
  }

  // ==================== 作业动作 ====================

  @Override
  public PageResult<Map<String, Object>> pageSkills(Map<String, String> params) {
    Page<OrchestrateSkill> page = new Page<>(pageNum(params), pageSize(params));
    LambdaQueryWrapper<OrchestrateSkill> wrapper = new LambdaQueryWrapper<>();
    String kw = params.get("keyword");
    if (StringUtils.hasText(kw)) {
      wrapper.and(w -> w.like(OrchestrateSkill::getSkillCode, kw).or().like(OrchestrateSkill::getSkillName, kw));
    }
    if (StringUtils.hasText(params.get("skillType"))) {
      wrapper.eq(OrchestrateSkill::getSkillType, params.get("skillType"));
    }
    wrapper.orderByAsc(OrchestrateSkill::getSkillId);
    Page<OrchestrateSkill> result = skillMapper.selectPage(page, wrapper);
    List<Map<String, Object>> rows = result.getRecords().stream()
        .map(this::toSkillRow).collect(Collectors.toList());
    return new PageResult<>(rows, result.getTotal());
  }

  private Map<String, Object> toSkillRow(OrchestrateSkill s) {
    Map<String, Object> row = new LinkedHashMap<>();
    row.put("skillId", s.getSkillId());
    row.put("skillCode", s.getSkillCode());
    row.put("skillName", s.getSkillName());
    row.put("skillType", s.getSkillType());
    row.put("skillTypeLabel", SKILL_TYPE_LABEL.getOrDefault(s.getSkillType(), s.getSkillType()));
    row.put("deviceModel", s.getDeviceModel());
    row.put("estimatedMs", s.getEstimatedMs());
    row.put("paramTemplate", s.getParamTemplate());
    return row;
  }

  private void applySkill(OrchestrateSkill s, Map<String, Object> body) {
    s.setSkillCode(str(body, "skillCode"));
    s.setSkillName(str(body, "skillName"));
    s.setSkillType(str(body, "skillType"));
    s.setDeviceModel(str(body, "deviceModel"));
    s.setEstimatedMs(lng(body, "estimatedMs"));
    s.setParamTemplate(str(body, "paramTemplate"));
  }

  @Override
  public Map<String, Object> createSkill(Map<String, Object> body) {
    OrchestrateSkill s = new OrchestrateSkill();
    applySkill(s, body);
    s.setCreatedAt(LocalDateTime.now());
    skillMapper.insert(s);
    return toSkillRow(s);
  }

  @Override
  public Map<String, Object> updateSkill(Long id, Map<String, Object> body) {
    OrchestrateSkill s = skillMapper.selectById(id);
    if (s == null) {
      throw new BusinessException(404, "作业动作不存在: " + id);
    }
    applySkill(s, body);
    skillMapper.updateById(s);
    return toSkillRow(s);
  }

  @Override
  public void deleteSkill(Long id) {
    skillMapper.deleteById(id);
  }

  // ==================== 路线 ====================

  @Override
  public PageResult<Map<String, Object>> pageRoutes(Map<String, String> params) {
    Page<OrchestrateRoute> page = new Page<>(pageNum(params), pageSize(params));
    LambdaQueryWrapper<OrchestrateRoute> wrapper = new LambdaQueryWrapper<>();
    String kw = params.get("keyword");
    if (StringUtils.hasText(kw)) {
      wrapper.and(w -> w.like(OrchestrateRoute::getRouteCode, kw).or().like(OrchestrateRoute::getRouteName, kw));
    }
    if (StringUtils.hasText(params.get("mapId"))) {
      wrapper.eq(OrchestrateRoute::getMapId, Long.valueOf(params.get("mapId")));
    }
    if (StringUtils.hasText(params.get("routeType"))) {
      wrapper.eq(OrchestrateRoute::getRouteType, params.get("routeType"));
    }
    wrapper.orderByAsc(OrchestrateRoute::getRouteId);
    Page<OrchestrateRoute> result = routeMapper.selectPage(page, wrapper);
    Map<Long, String> mapNames = mapNameCache();
    Map<Long, Long> nodeCount = routeNodeMapper.selectList(new LambdaQueryWrapper<OrchestrateRouteNode>())
        .stream().collect(Collectors.groupingBy(OrchestrateRouteNode::getRouteId, Collectors.counting()));
    List<Map<String, Object>> rows = result.getRecords().stream()
        .map(r -> toRouteRow(r, mapNames.get(r.getMapId()),
            nodeCount.getOrDefault(r.getRouteId(), 0L).intValue()))
        .collect(Collectors.toList());
    return new PageResult<>(rows, result.getTotal());
  }

  private Map<String, Object> toRouteRow(OrchestrateRoute r, String mapName, int nodeCount) {
    Map<String, Object> row = new LinkedHashMap<>();
    row.put("routeId", r.getRouteId());
    row.put("mapId", r.getMapId());
    row.put("mapName", mapName);
    row.put("routeCode", r.getRouteCode());
    row.put("routeName", r.getRouteName());
    row.put("routeType", r.getRouteType());
    row.put("routeTypeLabel", ROUTE_TYPE_LABEL.getOrDefault(r.getRouteType(), r.getRouteType()));
    row.put("totalDistance", r.getTotalDistance());
    row.put("nodeCount", nodeCount);
    row.put("expectedMs", r.getExpectedMs());
    return row;
  }

  @Override
  public Map<String, Object> getRouteDetail(Long id) {
    OrchestrateRoute r = routeMapper.selectById(id);
    if (r == null) {
      throw new BusinessException(404, "路线不存在: " + id);
    }
    Map<Long, OrchestrateNavpoint> navs = navCache();
    Map<String, Object> row = toRouteRow(r, mapNameCache().get(r.getMapId()),
        routeNodeMapper.selectCount(new LambdaQueryWrapper<OrchestrateRouteNode>()
            .eq(OrchestrateRouteNode::getRouteId, id)).intValue());
    List<Map<String, Object>> nodes = new ArrayList<>();
    routeNodeMapper.selectList(new LambdaQueryWrapper<OrchestrateRouteNode>()
            .eq(OrchestrateRouteNode::getRouteId, id).orderByAsc(OrchestrateRouteNode::getSortNum))
        .forEach(node -> {
          OrchestrateNavpoint nav = navs.get(node.getNavId());
          Map<String, Object> n = new LinkedHashMap<>();
          n.put("sortNum", node.getSortNum());
          n.put("navId", node.getNavId());
          n.put("navCode", nav == null ? null : nav.getNavCode());
          n.put("navName", nav == null ? null : nav.getNavName());
          n.put("arrivalAction", node.getArrivalAction());
          n.put("waitMs", node.getWaitMs());
          nodes.add(n);
        });
    row.put("nodes", nodes);
    return row;
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public Map<String, Object> createRoute(Map<String, Object> body) {
    OrchestrateRoute r = new OrchestrateRoute();
    applyRoute(r, body);
    r.setCreatedAt(LocalDateTime.now());
    routeMapper.insert(r);
    saveRouteNodes(r.getRouteId(), body.get("nodes"));
    return getRouteDetail(r.getRouteId());
  }

  private void applyRoute(OrchestrateRoute r, Map<String, Object> body) {
    r.setMapId(lng(body, "mapId"));
    r.setRouteCode(str(body, "routeCode"));
    r.setRouteName(str(body, "routeName"));
    r.setRouteType(str(body, "routeType") == null ? "patrol" : str(body, "routeType"));
    r.setTotalDistance(dec(body, "totalDistance"));
    r.setExpectedMs(lng(body, "expectedMs"));
  }

  @SuppressWarnings("unchecked")
  private void saveRouteNodes(Long routeId, Object nodesObj) {
    routeNodeMapper.delete(new LambdaQueryWrapper<OrchestrateRouteNode>()
        .eq(OrchestrateRouteNode::getRouteId, routeId));
    if (nodesObj == null) {
      return;
    }
    List<Map<String, Object>> nodes = (List<Map<String, Object>>) nodesObj;
    int sort = 1;
    for (Map<String, Object> node : nodes) {
      OrchestrateRouteNode rn = new OrchestrateRouteNode();
      rn.setRouteId(routeId);
      Object sortVal = node.get("sortNum");
      rn.setSortNum(sortVal == null ? sort : Integer.valueOf(sortVal.toString()));
      rn.setNavId(Long.valueOf(node.get("navId").toString()));
      rn.setArrivalAction(node.get("arrivalAction") == null ? null : node.get("arrivalAction").toString());
      Object waitVal = node.get("waitMs");
      rn.setWaitMs(waitVal == null ? 0L : Long.valueOf(waitVal.toString()));
      routeNodeMapper.insert(rn);
      sort++;
    }
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public Map<String, Object> updateRoute(Long id, Map<String, Object> body) {
    OrchestrateRoute r = routeMapper.selectById(id);
    if (r == null) {
      throw new BusinessException(404, "路线不存在: " + id);
    }
    applyRoute(r, body);
    routeMapper.updateById(r);
    if (body.containsKey("nodes")) {
      saveRouteNodes(id, body.get("nodes"));
    }
    return getRouteDetail(id);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void deleteRoute(Long id) {
    routeMapper.deleteById(id);
    routeNodeMapper.delete(new LambdaQueryWrapper<OrchestrateRouteNode>()
        .eq(OrchestrateRouteNode::getRouteId, id));
  }

  // ==================== 机器人地图同步 ====================

  @Override
  public List<Map<String, Object>> getRobotMaps(String deviceId) {
    List<RobotMap> robotMaps = robotMapMapper.selectList(
        new LambdaQueryWrapper<RobotMap>().eq(RobotMap::getDeviceId, deviceId));
    // 已同步的 robotMapId 集合
    Map<String, String> synced = mapMapper.selectList(new LambdaQueryWrapper<OrchestrateMap>()
            .isNotNull(OrchestrateMap::getRobotMapId))
        .stream().collect(Collectors.toMap(OrchestrateMap::getRobotMapId, OrchestrateMap::getMapName, (a, b) -> a));
    List<Map<String, Object>> rows = new ArrayList<>();
    for (RobotMap rm : robotMaps) {
      Map<String, Object> row = new LinkedHashMap<>();
      row.put("robotMapId", rm.getRobotMapId());
      row.put("mapName", rm.getMapName());
      row.put("scene", rm.getScene());
      row.put("resolution", rm.getResolution());
      row.put("gridWidth", rm.getGridWidth());
      row.put("gridHeight", rm.getGridHeight());
      row.put("versionNo", rm.getVersionNo());
      row.put("versionNote", rm.getVersionNote());
      List<Map<String, Object>> navpoints = parseNavpoints(rm.getNavpoints());
      row.put("navpoints", navpoints);
      row.put("navCount", navpoints.size());
      row.put("synced", synced.containsKey(rm.getRobotMapId()));
      rows.add(row);
    }
    return rows;
  }

  @SuppressWarnings("unchecked")
  private List<Map<String, Object>> parseNavpoints(String json) {
    if (!StringUtils.hasText(json)) {
      return new ArrayList<>();
    }
    try {
      return objectMapper.readValue(json, new TypeReference<List<Map<String, Object>>>() {});
    } catch (Exception e) {
      log.warn("解析机器人导航点JSON失败: {}", e.getMessage());
      return new ArrayList<>();
    }
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public Map<String, Object> syncRobotMaps(Map<String, Object> body) {
    String deviceId = str(body, "deviceId");
    Object idsObj = body.get("robotMapIds");
    if (deviceId == null || idsObj == null) {
      throw new BusinessException(400, "deviceId 与 robotMapIds 必填");
    }
    List<String> robotMapIds = new ArrayList<>();
    if (idsObj instanceof List) {
      for (Object o : (List<Object>) idsObj) {
        robotMapIds.add(o.toString());
      }
    } else {
      robotMapIds.add(idsObj.toString());
    }
    Map<String, String> synced = mapMapper.selectList(new LambdaQueryWrapper<OrchestrateMap>()
            .isNotNull(OrchestrateMap::getRobotMapId))
        .stream().collect(Collectors.toMap(OrchestrateMap::getRobotMapId, OrchestrateMap::getMapName, (a, b) -> a));
    int mapCount = 0;
    int navCount = 0;
    LocalDateTime now = LocalDateTime.now();
    for (String robotMapId : robotMapIds) {
      if (synced.containsKey(robotMapId)) {
        continue; // 已同步，跳过防重复导入
      }
      RobotMap rm = robotMapMapper.selectOne(new LambdaQueryWrapper<RobotMap>()
          .eq(RobotMap::getRobotMapId, robotMapId).last("LIMIT 1"));
      if (rm == null) {
        continue;
      }
      OrchestrateMap m = new OrchestrateMap();
      m.setMapName(rm.getMapName());
      m.setScene(StringUtils.hasText(rm.getScene()) ? rm.getScene() : "同步导入");
      m.setResolution(rm.getResolution());
      m.setOriginX(BigDecimal.ZERO);
      m.setOriginY(BigDecimal.ZERO);
      m.setOriginTheta(BigDecimal.ZERO);
      m.setGridWidth(rm.getGridWidth());
      m.setGridHeight(rm.getGridHeight());
      m.setVersionNo(rm.getVersionNo());
      m.setVersionNote(StringUtils.hasText(rm.getVersionNote())
          ? rm.getVersionNote() : "来自机器人同步（" + deviceId + "）");
      m.setRobotMapId(rm.getRobotMapId());
      m.setCreatedAt(now);
      mapMapper.insert(m);
      mapCount++;
      for (Map<String, Object> np : parseNavpoints(rm.getNavpoints())) {
        OrchestrateNavpoint n = new OrchestrateNavpoint();
        n.setMapId(m.getMapId());
        n.setZoneId(null);
        n.setNavCode(np.get("navCode") == null ? null : np.get("navCode").toString());
        n.setNavName(np.get("navName") == null ? null : np.get("navName").toString());
        n.setXCoord(dec(np, "xCoord"));
        n.setYCoord(dec(np, "yCoord"));
        n.setTheta(dec(np, "theta"));
        n.setPoiType(np.get("poiType") == null ? "waypoint" : np.get("poiType").toString());
        n.setCreatedAt(now);
        navpointMapper.insert(n);
        navCount++;
      }
    }
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("mapCount", mapCount);
    result.put("navCount", navCount);
    return result;
  }
}
