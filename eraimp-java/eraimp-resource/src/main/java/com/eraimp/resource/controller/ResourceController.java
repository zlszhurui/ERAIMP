package com.eraimp.resource.controller;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.resource.dto.PathResourceDTO;
import com.eraimp.resource.dto.RestrictedZoneDTO;
import com.eraimp.resource.dto.ZoneQueryDTO;
import com.eraimp.resource.entity.PathResource;
import com.eraimp.resource.entity.RestrictedZone;
import com.eraimp.resource.service.ResourceService;

import lombok.RequiredArgsConstructor;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 资源库控制器
 */
@RestController
@RequestMapping("/api/v1/resource")
@RequiredArgsConstructor
@Validated
public class ResourceController {

  private final ResourceService resourceService;

  // ==================== 路径资源 ====================

  /**
   * 分页查询路径列表
   */
  @GetMapping("/paths")
  public R<PageResult<PathResourceDTO>> pagePaths(ZoneQueryDTO queryDTO) {
    PageResult<PathResourceDTO> result = resourceService.pagePaths(queryDTO);
    return R.ok(result);
  }

  /**
   * 创建路径
   */
  @PostMapping("/paths")
  public R<PathResourceDTO> createPath(@RequestBody PathResource path) {
    PathResourceDTO dto = resourceService.createPath(path);
    return R.ok(dto);
  }

  /**
   * 删除路径
   */
  @DeleteMapping("/paths/{id}")
  public R<Void> deletePath(@PathVariable Long id) {
    resourceService.deletePath(id);
    return R.ok();
  }

  // ==================== 禁行区域 ====================

  /**
   * 分页查询禁行区域列表
   */
  @GetMapping("/restricted-zones")
  public R<PageResult<RestrictedZoneDTO>> pageRestrictedZones(ZoneQueryDTO queryDTO) {
    PageResult<RestrictedZoneDTO> result = resourceService.pageRestrictedZones(queryDTO);
    return R.ok(result);
  }

  /**
   * 创建禁行区域
   */
  @PostMapping("/restricted-zones")
  public R<RestrictedZoneDTO> createRestrictedZone(@RequestBody RestrictedZone zone) {
    RestrictedZoneDTO dto = resourceService.createRestrictedZone(zone);
    return R.ok(dto);
  }

  /**
   * 删除禁行区域
   */
  @DeleteMapping("/restricted-zones/{id}")
  public R<Void> deleteRestrictedZone(@PathVariable Long id) {
    resourceService.deleteRestrictedZone(id);
    return R.ok();
  }
}
