package com.eraimp.device.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eraimp.common.exception.BusinessException;
import com.eraimp.common.result.PageResult;
import com.eraimp.device.entity.Asset;
import com.eraimp.device.mapper.AssetMapper;
import com.eraimp.device.service.AssetService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 设备台账服务实现
 * 输出字段与前端 assetMock（ASSET_ROWS）严格一致
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssetServiceImpl implements AssetService {

  private final AssetMapper assetMapper;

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

  @Override
  public PageResult<Map<String, Object>> pageAssets(Map<String, String> params) {
    Page<Asset> page = new Page<>(pageNum(params), pageSize(params));
    LambdaQueryWrapper<Asset> wrapper = new LambdaQueryWrapper<>();
    String kw = params.get("keyword");
    if (StringUtils.hasText(kw)) {
      wrapper.and(w -> w.like(Asset::getAssetNo, kw)
          .or().like(Asset::getDeviceName, kw)
          .or().like(Asset::getSn, kw));
    }
    if (StringUtils.hasText(params.get("deviceType"))) {
      wrapper.eq(Asset::getDeviceType, params.get("deviceType"));
    }
    if (StringUtils.hasText(params.get("status"))) {
      wrapper.eq(Asset::getStatus, params.get("status"));
    }
    wrapper.orderByAsc(Asset::getId);
    Page<Asset> result = assetMapper.selectPage(page, wrapper);
    List<Map<String, Object>> rows = result.getRecords().stream()
        .map(this::toRow).collect(java.util.stream.Collectors.toList());
    return new PageResult<>(rows, result.getTotal());
  }

  private Map<String, Object> toRow(Asset a) {
    Map<String, Object> row = new LinkedHashMap<>();
    row.put("id", a.getId());
    row.put("assetNo", a.getAssetNo());
    row.put("deviceName", a.getDeviceName());
    row.put("deviceType", a.getDeviceType());
    row.put("brandModel", a.getBrandModel());
    row.put("sn", a.getSn());
    row.put("firmwareVersion", a.getFirmwareVersion());
    row.put("arrivalDate", a.getArrivalDate() == null ? null : a.getArrivalDate().toString());
    row.put("scene", a.getScene());
    row.put("status", a.getStatus());
    row.put("remark", a.getRemark());
    return row;
  }

  @Override
  public Map<String, Object> addAsset(Map<String, Object> body) {
    String assetNo = str(body, "assetNo");
    if (!StringUtils.hasText(assetNo)) {
      throw new BusinessException(400, "资产编号不能为空");
    }
    Long count = assetMapper.selectCount(
        new LambdaQueryWrapper<Asset>().eq(Asset::getAssetNo, assetNo));
    if (count > 0) {
      throw new BusinessException(400, "资产编号已存在: " + assetNo);
    }
    Asset a = new Asset();
    a.setAssetNo(assetNo);
    a.setDeviceName(str(body, "deviceName"));
    a.setDeviceType(str(body, "deviceType"));
    a.setBrandModel(str(body, "brandModel"));
    a.setSn(str(body, "sn"));
    a.setFirmwareVersion(str(body, "firmwareVersion"));
    a.setArrivalDate(parseDate(str(body, "arrivalDate")));
    a.setScene(str(body, "scene"));
    a.setStatus(StringUtils.hasText(str(body, "status")) ? str(body, "status") : "inventory");
    a.setRemark(str(body, "remark"));
    a.setCreatedAt(LocalDateTime.now());
    assetMapper.insert(a);
    log.info("台账登记资产: assetNo={}", assetNo);
    return toRow(a);
  }

  private LocalDate parseDate(String s) {
    if (!StringUtils.hasText(s)) {
      return null;
    }
    try {
      return LocalDate.parse(s.length() > 10 ? s.substring(0, 10) : s);
    } catch (Exception e) {
      return null;
    }
  }

  @Override
  public Map<String, Object> updateAsset(Long id, Map<String, Object> body) {
    Asset a = assetMapper.selectById(id);
    if (a == null) {
      throw new BusinessException(404, "资产不存在: " + id);
    }
    if (body.containsKey("assetNo")) { a.setAssetNo(str(body, "assetNo")); }
    if (body.containsKey("deviceName")) { a.setDeviceName(str(body, "deviceName")); }
    if (body.containsKey("deviceType")) { a.setDeviceType(str(body, "deviceType")); }
    if (body.containsKey("brandModel")) { a.setBrandModel(str(body, "brandModel")); }
    if (body.containsKey("sn")) { a.setSn(str(body, "sn")); }
    if (body.containsKey("firmwareVersion")) { a.setFirmwareVersion(str(body, "firmwareVersion")); }
    if (body.containsKey("arrivalDate")) { a.setArrivalDate(parseDate(str(body, "arrivalDate"))); }
    if (body.containsKey("scene")) { a.setScene(str(body, "scene")); }
    if (body.containsKey("status")) { a.setStatus(str(body, "status")); }
    if (body.containsKey("remark")) { a.setRemark(str(body, "remark")); }
    assetMapper.updateById(a);
    return toRow(a);
  }

  @Override
  public void deleteAsset(Long id) {
    Asset a = assetMapper.selectById(id);
    if (a == null) {
      throw new BusinessException(404, "资产不存在: " + id);
    }
    assetMapper.deleteById(id);
    log.info("台账删除资产: id={}, assetNo={}", id, a.getAssetNo());
  }

  @Override
  public Map<String, Long> getStats() {
    Map<String, Long> stats = new HashMap<>();
    stats.put("inventory", 0L);
    stats.put("pending", 0L);
    stats.put("enrolling", 0L);
    stats.put("verifying", 0L);
    stats.put("trial", 0L);
    stats.put("active", 0L);
    stats.put("retired", 0L);
    List<Asset> all = assetMapper.selectList(new LambdaQueryWrapper<Asset>());
    for (Asset a : all) {
      if (a.getStatus() != null && stats.containsKey(a.getStatus())) {
        stats.put(a.getStatus(), stats.get(a.getStatus()) + 1);
      }
    }
    return stats;
  }
}
