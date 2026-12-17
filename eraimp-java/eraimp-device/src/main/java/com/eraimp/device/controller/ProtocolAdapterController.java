package com.eraimp.device.controller;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.device.dto.request.ProtocolAdapterQueryDTO;
import com.eraimp.device.dto.response.ProtocolAdapterDTO;
import com.eraimp.device.service.ProtocolAdapterService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/adapters")
@RequiredArgsConstructor
public class ProtocolAdapterController {

    private final ProtocolAdapterService adapterService;

    @GetMapping
    public R<PageResult<ProtocolAdapterDTO>> pageAdapters(ProtocolAdapterQueryDTO queryDTO) {
        return R.ok(adapterService.pageAdapters(queryDTO));
    }

    @GetMapping("/{id}")
    public R<ProtocolAdapterDTO> getAdapterById(@PathVariable Long id) {
        return R.ok(adapterService.getAdapterById(id));
    }

    @PostMapping
    public R<ProtocolAdapterDTO> addAdapter(@RequestBody ProtocolAdapterDTO dto) {
        return R.ok(adapterService.addAdapter(dto));
    }

    @PutMapping("/{id}")
    public R<ProtocolAdapterDTO> updateAdapter(@PathVariable Long id, @RequestBody ProtocolAdapterDTO dto) {
        return R.ok(adapterService.updateAdapter(id, dto));
    }

    @DeleteMapping("/{id}")
    public R<Void> deleteAdapter(@PathVariable Long id) {
        adapterService.deleteAdapter(id);
        return R.ok();
    }

    @PostMapping("/{id}/upload")
    public R<ProtocolAdapterDTO> uploadFile(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        return R.ok(adapterService.uploadAdapterFile(id, file));
    }

    @GetMapping("/{id}/download")
    public void downloadFile(@PathVariable Long id, HttpServletResponse response) {
        adapterService.downloadAdapterFile(id, response);
    }

    @PutMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        adapterService.updateStatus(id, body.get("status"));
        return R.ok();
    }

    @GetMapping("/enabled")
    public R<List<ProtocolAdapterDTO>> listEnabled() {
        return R.ok(adapterService.listEnabledAdapters());
    }
}
