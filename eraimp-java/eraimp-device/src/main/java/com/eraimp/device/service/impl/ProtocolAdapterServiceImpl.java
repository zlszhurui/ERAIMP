package com.eraimp.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eraimp.common.exception.BusinessException;
import com.eraimp.common.result.PageResult;
import com.eraimp.device.convert.ProtocolAdapterConvert;
import com.eraimp.device.dto.request.ProtocolAdapterQueryDTO;
import com.eraimp.device.dto.response.ProtocolAdapterDTO;
import com.eraimp.device.entity.ProtocolAdapter;
import com.eraimp.device.mapper.ProtocolAdapterMapper;
import com.eraimp.device.service.ProtocolAdapterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProtocolAdapterServiceImpl implements ProtocolAdapterService {

    private final ProtocolAdapterMapper adapterMapper;
    private final ProtocolAdapterConvert adapterConvert;

    @Value("${adapter.upload-dir:d:/ERAIMP/adapter-files}")
    private String uploadDir;

    @Override
    public PageResult<ProtocolAdapterDTO> pageAdapters(ProtocolAdapterQueryDTO queryDTO) {
        Page<ProtocolAdapter> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<ProtocolAdapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(queryDTO.getAdapterName()),
                ProtocolAdapter::getAdapterName, queryDTO.getAdapterName())
            .eq(StringUtils.hasText(queryDTO.getManufacturer()),
                ProtocolAdapter::getManufacturer, queryDTO.getManufacturer())
            .eq(StringUtils.hasText(queryDTO.getRobotModel()),
                ProtocolAdapter::getRobotModel, queryDTO.getRobotModel())
            .eq(StringUtils.hasText(queryDTO.getProtocolType()),
                ProtocolAdapter::getProtocolType, queryDTO.getProtocolType())
            .eq(StringUtils.hasText(queryDTO.getStatus()),
                ProtocolAdapter::getStatus, queryDTO.getStatus())
            .orderByDesc(ProtocolAdapter::getCreatedAt);

        IPage<ProtocolAdapter> adapterPage = adapterMapper.selectPage(page, wrapper);

        List<ProtocolAdapterDTO> dtoList = adapterPage.getRecords().stream()
            .map(adapterConvert::toDTO)
            .collect(Collectors.toList());

        return new PageResult<>(dtoList, adapterPage.getTotal());
    }

    @Override
    public ProtocolAdapterDTO getAdapterById(Long id) {
        ProtocolAdapter adapter = adapterMapper.selectById(id);
        if (adapter == null) {
            throw new BusinessException(404, "适配器不存在: " + id);
        }
        return adapterConvert.toDTO(adapter);
    }

    @Override
    public ProtocolAdapterDTO addAdapter(ProtocolAdapterDTO dto) {
        LambdaQueryWrapper<ProtocolAdapter> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(ProtocolAdapter::getAdapterCode, dto.getAdapterCode());
        Long count = adapterMapper.selectCount(checkWrapper);
        if (count > 0) {
            throw new BusinessException(400, "适配器编码已存在: " + dto.getAdapterCode());
        }

        ProtocolAdapter adapter = new ProtocolAdapter();
        adapter.setAdapterCode(dto.getAdapterCode());
        adapter.setAdapterName(dto.getAdapterName());
        adapter.setManufacturer(dto.getManufacturer());
        adapter.setRobotModel(dto.getRobotModel());
        adapter.setProtocolType(dto.getProtocolType());
        adapter.setAdapterType(dto.getAdapterType());
        adapter.setVersion(dto.getVersion() != null ? dto.getVersion() : "1.0.0");
        adapter.setEntryClass(dto.getEntryClass());
        adapter.setConfigSchema(dto.getConfigSchema());
        adapter.setDescription(dto.getDescription());
        adapter.setDeployHost(dto.getDeployHost());
        adapter.setDeployNetwork(dto.getDeployNetwork());
        adapter.setMiddleware(dto.getMiddleware());
        adapter.setSdkEntry(dto.getSdkEntry());
        adapter.setInterfaceMapping(dto.getInterfaceMapping());
        adapter.setStatus("disabled");
        adapter.setFileSize(0L);

        adapterMapper.insert(adapter);
        log.info("新增适配器成功: code={}", adapter.getAdapterCode());

        return adapterConvert.toDTO(adapter);
    }

    @Override
    public ProtocolAdapterDTO updateAdapter(Long id, ProtocolAdapterDTO dto) {
        ProtocolAdapter existing = adapterMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(404, "适配器不存在: " + id);
        }

        existing.setAdapterName(dto.getAdapterName());
        existing.setManufacturer(dto.getManufacturer());
        existing.setRobotModel(dto.getRobotModel());
        existing.setProtocolType(dto.getProtocolType());
        existing.setAdapterType(dto.getAdapterType());
        existing.setVersion(dto.getVersion());
        existing.setEntryClass(dto.getEntryClass());
        existing.setConfigSchema(dto.getConfigSchema());
        existing.setDescription(dto.getDescription());
        existing.setDeployHost(dto.getDeployHost());
        existing.setDeployNetwork(dto.getDeployNetwork());
        existing.setMiddleware(dto.getMiddleware());
        existing.setSdkEntry(dto.getSdkEntry());
        existing.setInterfaceMapping(dto.getInterfaceMapping());

        adapterMapper.updateById(existing);
        log.info("更新适配器成功: id={}", id);

        return adapterConvert.toDTO(adapterMapper.selectById(id));
    }

    @Override
    public void deleteAdapter(Long id) {
        ProtocolAdapter existing = adapterMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(404, "适配器不存在: " + id);
        }

        if (StringUtils.hasText(existing.getFilePath())) {
            try {
                Files.deleteIfExists(Paths.get(existing.getFilePath()));
            } catch (IOException e) {
                log.warn("删除适配器文件失败: {}", existing.getFilePath(), e);
            }
        }

        adapterMapper.deleteById(id);
        log.info("删除适配器成功: id={}", id);
    }

    @Override
    public ProtocolAdapterDTO uploadAdapterFile(Long id, MultipartFile file) {
        ProtocolAdapter adapter = adapterMapper.selectById(id);
        if (adapter == null) {
            throw new BusinessException(404, "适配器不存在: " + id);
        }

        if (file.isEmpty()) {
            throw new BusinessException(400, "上传文件不能为空");
        }

        try {
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String originalName = file.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf("."));
            }
            String storedName = adapter.getAdapterCode() + "-" + adapter.getVersion() + ext;
            Path filePath = Paths.get(uploadDir, storedName);

            file.transferTo(filePath.toFile());

            if (StringUtils.hasText(adapter.getFilePath())) {
                Files.deleteIfExists(Paths.get(adapter.getFilePath()));
            }

            adapter.setFileName(originalName);
            adapter.setFilePath(filePath.toString());
            adapter.setFileSize(file.getSize());
            adapterMapper.updateById(adapter);

            log.info("适配器文件上传成功: id={}, file={}", id, storedName);
            return adapterConvert.toDTO(adapter);
        } catch (IOException e) {
            log.error("适配器文件上传失败: id={}", id, e);
            throw new BusinessException(500, "文件上传失败: " + e.getMessage());
        }
    }

    @Override
    public void downloadAdapterFile(Long id, HttpServletResponse response) {
        ProtocolAdapter adapter = adapterMapper.selectById(id);
        if (adapter == null) {
            throw new BusinessException(404, "适配器不存在: " + id);
        }
        if (!StringUtils.hasText(adapter.getFilePath())) {
            throw new BusinessException(400, "该适配器未上传文件");
        }

        Path filePath = Paths.get(adapter.getFilePath());
        if (!Files.exists(filePath)) {
            throw new BusinessException(404, "适配器文件不存在于磁盘: " + adapter.getFilePath());
        }

        try {
            response.setContentType("application/octet-stream");
            String encodedName = java.net.URLEncoder.encode(
                adapter.getFileName() != null ? adapter.getFileName() : filePath.getFileName().toString(), "UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + encodedName + "\"");
            response.setContentLengthLong(Files.size(filePath));

            try (OutputStream os = response.getOutputStream()) {
                Files.copy(filePath, os);
                os.flush();
            }
            log.info("适配器文件下载成功: id={}, file={}", id, adapter.getFileName());
        } catch (IOException e) {
            log.error("适配器文件下载失败: id={}", id, e);
            throw new BusinessException(500, "文件下载失败: " + e.getMessage());
        }
    }

    @Override
    public void updateStatus(Long id, String status) {
        ProtocolAdapter adapter = adapterMapper.selectById(id);
        if (adapter == null) {
            throw new BusinessException(404, "适配器不存在: " + id);
        }
        if (!"enabled".equals(status) && !"disabled".equals(status) && !"testing".equals(status)) {
            throw new BusinessException(400, "无效状态: " + status);
        }
        adapter.setStatus(status);
        adapterMapper.updateById(adapter);
        log.info("适配器状态更新: id={}, status={}", id, status);
    }

    @Override
    public List<ProtocolAdapterDTO> listEnabledAdapters() {
        LambdaQueryWrapper<ProtocolAdapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProtocolAdapter::getStatus, "enabled")
            .orderByDesc(ProtocolAdapter::getCreatedAt);
        return adapterMapper.selectList(wrapper).stream()
            .map(adapterConvert::toDTO)
            .collect(Collectors.toList());
    }
}
