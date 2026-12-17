package com.eraimp.resource.service;

import com.eraimp.common.result.PageResult;
import com.eraimp.resource.dto.PathResourceDTO;
import com.eraimp.resource.dto.RestrictedZoneDTO;
import com.eraimp.resource.dto.ZoneQueryDTO;
import com.eraimp.resource.entity.PathResource;
import com.eraimp.resource.entity.RestrictedZone;

/**
 * 资源库服务接口
 */
public interface ResourceService {

  /**
   * 分页查询路径列表
   */
  PageResult<PathResourceDTO> pagePaths(ZoneQueryDTO queryDTO);

  /**
   * 创建路径
   */
  PathResourceDTO createPath(PathResource path);

  /**
   * 删除路径
   */
  void deletePath(Long id);

  /**
   * 分页查询禁行区域列表
   */
  PageResult<RestrictedZoneDTO> pageRestrictedZones(ZoneQueryDTO queryDTO);

  /**
   * 创建禁行区域
   */
  RestrictedZoneDTO createRestrictedZone(RestrictedZone zone);

  /**
   * 删除禁行区域
   */
  void deleteRestrictedZone(Long id);
}
