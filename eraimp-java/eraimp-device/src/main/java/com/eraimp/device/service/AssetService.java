package com.eraimp.device.service;

import java.util.Map;

import com.eraimp.common.result.PageResult;

/**
 * 设备台账服务
 */
public interface AssetService {

  /** 分页查询（keyword/deviceType/status） */
  PageResult<Map<String, Object>> pageAssets(Map<String, String> params);

  /** 登记资产（设备新增唯一入口） */
  Map<String, Object> addAsset(Map<String, Object> body);

  /** 更新资产 */
  Map<String, Object> updateAsset(Long id, Map<String, Object> body);

  /** 删除资产（逻辑删） */
  void deleteAsset(Long id);

  /** 状态统计（inventory/enrolling/verifying/trial/active/retired/pending） */
  Map<String, Long> getStats();
}
