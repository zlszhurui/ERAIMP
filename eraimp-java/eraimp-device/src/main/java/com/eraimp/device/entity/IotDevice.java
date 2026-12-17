package com.eraimp.device.entity;

import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/** IoT 设备（biz_iot_device） */
@Data
@TableName("biz_iot_device")
public class IotDevice {

  @TableId(type = IdType.AUTO)
  private Long iotId;

  private String iotCode;
  private String iotName;
  /** elevator/gate/door/fire/light */
  private String iotType;
  private String location;
  private String protocol;
  private Integer online;
  private String extra;

  @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Shanghai")
  private LocalDate createTime;
}
