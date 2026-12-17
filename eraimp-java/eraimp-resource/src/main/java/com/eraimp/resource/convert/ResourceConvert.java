package com.eraimp.resource.convert;

import org.mapstruct.Mapper;

import com.eraimp.resource.dto.PathResourceDTO;
import com.eraimp.resource.dto.RestrictedZoneDTO;
import com.eraimp.resource.entity.PathResource;
import com.eraimp.resource.entity.RestrictedZone;

/**
 * 资源对象转换器
 */
@Mapper(componentModel = "spring")
public interface ResourceConvert {

  /**
   * 路径资源实体转DTO
   */
  PathResourceDTO toPathDTO(PathResource pathResource);

  /**
   * 禁行区域实体转DTO
   */
  RestrictedZoneDTO toZoneDTO(RestrictedZone restrictedZone);
}
