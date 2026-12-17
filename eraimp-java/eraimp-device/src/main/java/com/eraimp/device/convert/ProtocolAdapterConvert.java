package com.eraimp.device.convert;

import com.eraimp.device.dto.response.ProtocolAdapterDTO;
import com.eraimp.device.entity.ProtocolAdapter;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProtocolAdapterConvert {

    ProtocolAdapterDTO toDTO(ProtocolAdapter entity);
}
