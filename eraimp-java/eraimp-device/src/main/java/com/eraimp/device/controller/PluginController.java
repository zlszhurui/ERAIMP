package com.eraimp.device.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eraimp.common.result.PageResult;
import com.eraimp.device.entity.PluginCommandLog;
import com.eraimp.device.entity.PluginEventLog;
import com.eraimp.device.entity.PluginRobot;
import com.eraimp.device.grpc.PluginSession;
import com.eraimp.device.grpc.PluginSessionRegistry;
import com.eraimp.device.mapper.PluginCommandLogMapper;
import com.eraimp.device.mapper.PluginEventLogMapper;
import com.eraimp.device.mapper.PluginRobotMapper;
import com.eraimp.device.service.PluginCommandService;

import com.eraimp.common.result.R;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 机器人插件接入管理：在线机器人、命令调试、事件流、驱动下载。
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/plugin")
@RequiredArgsConstructor
public class PluginController {

    private final PluginSessionRegistry registry;
    private final PluginCommandService commandService;
    private final PluginCommandLogMapper commandLogMapper;
    private final PluginEventLogMapper eventLogMapper;
    private final PluginRobotMapper pluginRobotMapper;

    @Value("${plugin.grpc-port:9090}")
    private int grpcPort;

    @Value("${plugin.driver-dir:d:/ERAIMP/driver-files}")
    private String driverDir;

    /** 接入概览：gRPC 地址 + 在线统计 */
    @GetMapping("/overview")
    public R<Map<String, Object>> overview() {
        List<PluginSession> online = registry.listOnline();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("grpcPort", grpcPort);
        data.put("protocol", "grpc CommandStream (plugin.v1)");
        data.put("onlineCount", online.size());
        data.put("totalRegistered", registry.snapshot().size());
        return R.ok(data);
    }

    /** 在线机器人列表（含心跳指标） */
    @GetMapping("/robots")
    public R<List<Map<String, Object>>> robots() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (PluginSession s : registry.listOnline()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("serialNumber", s.getSerialNumber());
            m.put("pluginName", s.getPluginName());
            m.put("vendor", s.getVendor());
            m.put("version", s.getVersion());
            m.put("deviceType", s.getDeviceType());
            m.put("model", s.getModel());
            m.put("robotId", s.getRobotId());
            m.put("robotName", s.getRobotName());
            m.put("cameraStreams", s.getCameraStreams());
            m.put("online", s.isOnline());
            m.put("registeredAt", s.getRegisteredAt());
            m.put("lastHeartbeatAt", s.getLastHeartbeatAt());
            m.put("metrics", s.getMetrics());
            m.put("pendingCount", s.getPendingCount());
            list.add(m);
        }
        return R.ok(list);
    }

    /** 命令下发调试：同步等待插件回传结果 */
    @PostMapping("/command")
    public R<Map<String, Object>> command(@RequestBody Map<String, Object> body) {
        String serialNumber = String.valueOf(body.get("serialNumber"));
        String capabilityId = String.valueOf(body.getOrDefault("capabilityId", ""));
        String command = String.valueOf(body.getOrDefault("command", ""));
        @SuppressWarnings("unchecked")
        Map<String, Object> parameters = (Map<String, Object>) body.getOrDefault("parameters", new LinkedHashMap<String, Object>());
        Long timeoutMs = body.get("timeoutMs") == null ? null : Long.valueOf(String.valueOf(body.get("timeoutMs")));
        return R.ok(commandService.sendCommand(serialNumber, capabilityId, command, parameters, timeoutMs));
    }

    /** 最近命令日志 */
    @GetMapping("/commands")
    public R<List<PluginCommandLog>> commands(@RequestParam(defaultValue = "50") int limit) {
        return R.ok(commandLogMapper.selectList(
                new QueryWrapper<PluginCommandLog>().orderByDesc("id").last("LIMIT " + Math.min(Math.max(limit, 1), 200))));
    }

    /** 控制历史分页查询（serialNumber / capabilityId 筛选，回填设备名） */
    @GetMapping("/commands/page")
    public R<PageResult<PluginCommandLog>> commandPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String serialNumber,
            @RequestParam(required = false) String capabilityId) {
        LambdaQueryWrapper<PluginCommandLog> wrapper = new LambdaQueryWrapper<>();
        if (serialNumber != null && !serialNumber.isEmpty()) {
            wrapper.eq(PluginCommandLog::getSerialNumber, serialNumber);
        }
        if (capabilityId != null && !capabilityId.isEmpty()) {
            wrapper.eq(PluginCommandLog::getCapabilityId, capabilityId);
        }
        wrapper.orderByDesc(PluginCommandLog::getId);
        IPage<PluginCommandLog> result = commandLogMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        // 回填设备名（serial_number → biz_plugin_robot.robot_name）
        Map<String, String> nameMap = new HashMap<>();
        for (PluginRobot robot : pluginRobotMapper.selectList(null)) {
            nameMap.put(robot.getSerialNumber(), robot.getRobotName() != null ? robot.getRobotName() : robot.getSerialNumber());
        }
        result.getRecords().forEach(l -> l.setRobotName(nameMap.get(l.getSerialNumber())));
        return R.ok(new PageResult<>(result.getRecords(), result.getTotal()));
    }

    /** 最近事件流 */
    @GetMapping("/events")
    public R<List<PluginEventLog>> events(@RequestParam(defaultValue = "50") int limit) {
        return R.ok(eventLogMapper.selectList(
                new QueryWrapper<PluginEventLog>().orderByDesc("id").last("LIMIT " + Math.min(Math.max(limit, 1), 200))));
    }

    /** 驱动包列表（平台侧配套：驱动下载入口） */
    @GetMapping("/drivers")
    public R<List<Map<String, Object>>> drivers() {
        List<Map<String, Object>> list = new ArrayList<>();
        File dir = new File(driverDir);
        if (dir.isDirectory()) {
            File[] files = dir.listFiles(f -> f.isFile() && f.getName().toLowerCase().endsWith(".zip"));
            if (files != null) {
                for (File f : files) {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("fileName", f.getName());
                    m.put("sizeBytes", f.length());
                    m.put("sizeMb", Math.round(f.length() / 1024.0 / 1024.0 * 10) / 10.0);
                    m.put("lastModified", f.lastModified());
                    list.add(m);
                }
            }
        }
        return R.ok(list);
    }

    /** 驱动下载 */
    @GetMapping("/drivers/download")
    public ResponseEntity<Resource> downloadDriver(@RequestParam("file") String fileName) throws IOException {
        // 防目录穿越：只允许纯文件名
        if (fileName.contains("\\") || fileName.contains("/") || fileName.contains("..")) {
            return ResponseEntity.badRequest().build();
        }
        File file = new File(driverDir, fileName);
        if (!file.isFile()) {
            return ResponseEntity.notFound().build();
        }
        Resource resource = new FileSystemResource(file);
        String contentType = Files.probeContentType(file.toPath());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType != null ? contentType : "application/octet-stream"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(resource);
    }
}
