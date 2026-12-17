package com.eraimp.device.service;

import com.eraimp.common.result.PageResult;
import com.eraimp.device.dto.request.ProtocolAdapterQueryDTO;
import com.eraimp.device.dto.response.ProtocolAdapterDTO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface ProtocolAdapterService {

    PageResult<ProtocolAdapterDTO> pageAdapters(ProtocolAdapterQueryDTO queryDTO);

    ProtocolAdapterDTO getAdapterById(Long id);

    ProtocolAdapterDTO addAdapter(ProtocolAdapterDTO dto);

    ProtocolAdapterDTO updateAdapter(Long id, ProtocolAdapterDTO dto);

    void deleteAdapter(Long id);

    ProtocolAdapterDTO uploadAdapterFile(Long id, MultipartFile file);

    void downloadAdapterFile(Long id, HttpServletResponse response);

    void updateStatus(Long id, String status);

    List<ProtocolAdapterDTO> listEnabledAdapters();
}
