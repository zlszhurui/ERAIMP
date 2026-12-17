package com.eraimp.resource.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.eraimp.common.exception.BusinessException;
import com.eraimp.common.result.PageResult;
import com.eraimp.resource.convert.ResourceConvert;
import com.eraimp.resource.dto.PathResourceDTO;
import com.eraimp.resource.dto.RestrictedZoneDTO;
import com.eraimp.resource.dto.ZoneQueryDTO;
import com.eraimp.resource.entity.PathResource;
import com.eraimp.resource.entity.RestrictedZone;
import com.eraimp.resource.mapper.PathResourceMapper;
import com.eraimp.resource.mapper.RestrictedZoneMapper;
import com.eraimp.resource.service.ResourceService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 资源库服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResourceServiceImpl implements ResourceService {

  private final PathResourceMapper pathResourceMapper;
  private final RestrictedZoneMapper restrictedZoneMapper;
  private final ResourceConvert resourceConvert;

  // ==================== 路径资源 ====================

  @Override
  public PageResult<PathResourceDTO> pagePaths(ZoneQueryDTO queryDTO) {
    Page<PathResource> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

    LambdaQueryWrapper<PathResource> wrapper = new LambdaQueryWrapper<>();
    wrapper.like(StringUtils.hasText(queryDTO.getName()),
            PathResource::getPathName, queryDTO.getName())
        .eq(StringUtils.hasText(queryDTO.getType()),
            PathResource::getPathType, queryDTO.getType())
        .eq(StringUtils.hasText(queryDTO.getStatus()),
            PathResource::getStatus, queryDTO.getStatus())
        .orderByDesc(PathResource::getCreatedAt);

    IPage<PathResource> pathPage = pathResourceMapper.selectPage(page, wrapper);

    List<PathResourceDTO> dtoList = pathPage.getRecords().stream()
        .map(resourceConvert::toPathDTO)
        .collect(Collectors.toList());

    return new PageResult<>(dtoList, pathPage.getTotal());
  }

  @Override
  public PathResourceDTO createPath(PathResource path) {
    // 检查路径编码是否重复
    LambdaQueryWrapper<PathResource> checkWrapper = new LambdaQueryWrapper<>();
    checkWrapper.eq(PathResource::getPathCode, path.getPathCode());
    Long count = pathResourceMapper.selectCount(checkWrapper);
    if (count > 0) {
      throw new BusinessException(400, "路径编码已存在: " + path.getPathCode());
    }

    if (path.getStatus() == null) {
      path.setStatus("active");
    }

    pathResourceMapper.insert(path);
    log.info("创建路径成功: pathCode={}", path.getPathCode());

    return resourceConvert.toPathDTO(path);
  }

  @Override
  public void deletePath(Long id) {
    PathResource existing = pathResourceMapper.selectById(id);
    if (existing == null) {
      throw new BusinessException(404, "路径不存在: " + id);
    }

    pathResourceMapper.deleteById(id);
    log.info("删除路径成功: id={}", id);
  }

  // ==================== 禁行区域 ====================

  @Override
  public PageResult<RestrictedZoneDTO> pageRestrictedZones(ZoneQueryDTO queryDTO) {
    Page<RestrictedZone> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

    LambdaQueryWrapper<RestrictedZone> wrapper = new LambdaQueryWrapper<>();
    wrapper.like(StringUtils.hasText(queryDTO.getName()),
            RestrictedZone::getZoneName, queryDTO.getName())
        .eq(StringUtils.hasText(queryDTO.getType()),
            RestrictedZone::getZoneType, queryDTO.getType())
        .eq(StringUtils.hasText(queryDTO.getStatus()),
            RestrictedZone::getStatus, queryDTO.getStatus())
        .orderByDesc(RestrictedZone::getCreatedAt);

    IPage<RestrictedZone> zonePage = restrictedZoneMapper.selectPage(page, wrapper);

    List<RestrictedZoneDTO> dtoList = zonePage.getRecords().stream()
        .map(resourceConvert::toZoneDTO)
        .collect(Collectors.toList());

    return new PageResult<>(dtoList, zonePage.getTotal());
  }

  @Override
  public RestrictedZoneDTO createRestrictedZone(RestrictedZone zone) {
    // 检查区域编码是否重复
    LambdaQueryWrapper<RestrictedZone> checkWrapper = new LambdaQueryWrapper<>();
    checkWrapper.eq(RestrictedZone::getZoneCode, zone.getZoneCode());
    Long count = restrictedZoneMapper.selectCount(checkWrapper);
    if (count > 0) {
      throw new BusinessException(400, "区域编码已存在: " + zone.getZoneCode());
    }

    if (zone.getStatus() == null) {
      zone.setStatus("active");
    }
    if (zone.getZoneType() == null) {
      zone.setZoneType("permanent");
    }

    restrictedZoneMapper.insert(zone);
    log.info("创建禁行区域成功: zoneCode={}", zone.getZoneCode());

    return resourceConvert.toZoneDTO(zone);
  }

  @Override
  public void deleteRestrictedZone(Long id) {
    RestrictedZone existing = restrictedZoneMapper.selectById(id);
    if (existing == null) {
      throw new BusinessException(404, "禁行区域不存在: " + id);
    }

    restrictedZoneMapper.deleteById(id);
    log.info("删除禁行区域成功: id={}", id);
  }
}
