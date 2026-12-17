package com.eraimp.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.eraimp.auth.entity.SysUser;

import org.apache.ibatis.annotations.Param;

/**
 * 系统用户Mapper
 */
public interface SysUserMapper extends BaseMapper<SysUser> {

  /**
   * 根据用户名查询用户
   *
   * @param username 用户名
   * @return 用户信息
   */
  SysUser selectUserByUsername(@Param("username") String username);
}
