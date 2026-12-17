package com.eraimp.auth.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import com.eraimp.common.base.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统用户实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 用户名 */
  private String username;

  /** 密码（加密存储） */
  private String password;

  /** 昵称 */
  private String nickname;

  /** 邮箱 */
  private String email;

  /** 手机号 */
  private String phone;

  /** 状态（0=禁用，1=启用） */
  private Integer status;

  /** 部门ID */
  private Long deptId;

  /** 角色ID列表（非数据库字段） */
  @TableField(exist = false)
  private Long[] roleIds;

  /** 以下字段在 sys_user 表中不存在，覆盖父类字段 */
  @TableField(exist = false)
  private String createdBy;

  @TableField(exist = false)
  private String updatedBy;

  /** 逻辑删除标记 */
  @TableLogic
  @TableField("is_deleted")
  private Integer isDeleted;
}
