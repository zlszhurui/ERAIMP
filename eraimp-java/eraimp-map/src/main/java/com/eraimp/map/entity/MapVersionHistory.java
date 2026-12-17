package com.eraimp.map.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 地图版本历史实体
 * 对应数据库 map_version_history 表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("map_version_history")
public class MapVersionHistory extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 地图ID */
  private Long mapId;

  /** 版本号 */
  private String version;

  /** 文件路径 */
  private String filePath;

  /** 变更描述 */
  private String changeDescription;

  /** 发布人 */
  private String publishedBy;

  /** 发布时间 */
  private LocalDateTime publishedAt;
}
