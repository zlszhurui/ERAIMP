package com.eraimp.device.dto.response;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ProtocolAdapterDTO implements Serializable {

    private static final long serialVersionUID = 1L;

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
    private String deployHost;
    private String deployNetwork;
    private String middleware;
    private String sdkEntry;
    private String interfaceMapping;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
