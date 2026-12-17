package com.eraimp.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("protocol_adapter")
public class ProtocolAdapter implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String adapterCode;
    private String adapterName;
    private String manufacturer;
    private String robotModel;
    private String protocolType;
    private String adapterType;
    private String version;
    private String filePath;
    private String fileName;
    private Long fileSize;
    private String entryClass;
    private String configSchema;
    private String status;
    private String description;
    /** 机型分册：部署主机（如 机载 ORIN / 边缘计算设备 / 内置工控主机） */
    private String deployHost;
    /** 机型分册：网段要求（如 与机器人同网段 192.168.123.x） */
    private String deployNetwork;
    /** 机型分册：中间件（ROS2 / DDS / MQTT / HTTP 及关键环境变量） */
    private String middleware;
    /** 机型分册：SDK 获取入口（厂商渠道 / 平台驱动下载） */
    private String sdkEntry;
    /** 机型分册：接口映射说明（平台能力/命令 → 厂商接口 的映射表文本） */
    private String interfaceMapping;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private Integer isDeleted;
}
