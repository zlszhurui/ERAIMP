package com.eraimp.device.dto.request;

import com.eraimp.common.base.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProtocolAdapterQueryDTO extends PageParam {

    private static final long serialVersionUID = 1L;

    private String adapterName;
    private String manufacturer;
    private String robotModel;
    private String protocolType;
    private String status;
}
