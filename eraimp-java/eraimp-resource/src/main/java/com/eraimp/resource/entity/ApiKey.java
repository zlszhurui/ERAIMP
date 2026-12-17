package com.eraimp.resource.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/** 开放平台 API 密钥（biz_api_key） */
@Data
@TableName("biz_api_key")
public class ApiKey {

  @TableId(type = IdType.AUTO)
  private Long keyId;

  private String name;
  private String ak;
  private String scope;
  private String expireTime;
  /** active/disabled */
  private String status;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
  private LocalDateTime lastCallTime;

  private Integer todayCalls;
}
