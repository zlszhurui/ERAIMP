package com.eraimp.map.convert;

import org.mapstruct.Mapper;

import com.eraimp.map.dto.MapInfoDTO;
import com.eraimp.map.dto.MapPointDTO;
import com.eraimp.map.entity.MapInfo;
import com.eraimp.map.entity.MapPoint;

/**
 * 地图对象转换器
 */
@Mapper(componentModel = "spring")
public interface MapConvert {

  /**
   * 地图信息实体转DTO
   */
  MapInfoDTO toDTO(MapInfo mapInfo);

  /**
   * 地图点位实体转DTO
   */
  MapPointDTO toPointDTO(MapPoint mapPoint);

  /**
   * 地图点位DTO转实体
   */
  MapPoint toPointEntity(MapPointDTO dto);
}
