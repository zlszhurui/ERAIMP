package com.eraimp.common.base;

import java.io.Serializable;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;

import lombok.Data;

/**
 * 实体基类
 * 包含公共字段：主键、创建/更新时间、创建/更新人、逻辑删除标记
 */
@Data
public abstract class BaseEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 主键ID */
  @TableId(type = IdType.AUTO)
  private Long id;

  /** 创建时间 */
  private LocalDateTime createdAt;

  /** 更新时间 */
  private LocalDateTime updatedAt;

  /** 创建人 */
  private String createdBy;

  /** 更新人 */
  private String updatedBy;

  /** 逻辑删除标记（0=未删除，1=已删除） */
  private Integer isDeleted;
}
