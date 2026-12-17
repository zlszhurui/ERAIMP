package com.eraimp.device.service.impl;

import com.eraimp.common.exception.BusinessException;
import com.eraimp.device.entity.Device;
import com.eraimp.device.mapper.DeviceMapper;
import com.eraimp.device.service.RobotControlService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class RobotControlServiceImpl implements RobotControlService {

    private final DeviceMapper deviceMapper;

    @Value("${robot.bridge-url:http://localhost:8099}")
    private String bridgeUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public String resolveRobotAddr(Long deviceId) {
        Device device = deviceMapper.selectById(deviceId);
        if (device == null) {
            throw new BusinessException(404, "设备不存在: " + deviceId);
        }
        String ip = device.getIpAddress();
        if (!StringUtils.hasText(ip)) {
            throw new BusinessException(400, "设备未配置IP地址: " + deviceId);
        }
        Integer port = device.getPort();
        if (port == null || port == 0) {
            port = 50051;
        }
        return ip + ":" + port;
    }

    @Override
    public Map<String, Object> executeCommand(Long deviceId, String capabilityId, String command, Map<String, Object> params) {
        String robotAddr = resolveRobotAddr(deviceId);
        String url = bridgeUrl + "/command";

        Map<String, Object> body = new HashMap<>();
        body.put("addr", robotAddr);
        body.put("capability_id", capabilityId);
        body.put("command", command);
        if (params != null) {
            body.putAll(params);
        }

        log.info("Robot command: device={}, cap={}, cmd={}, addr={}", deviceId, capabilityId, command, robotAddr);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<Map> resp = restTemplate.postForEntity(url, entity, Map.class);
            @SuppressWarnings("unchecked")
            Map<String, Object> result = resp.getBody() != null ? resp.getBody() : Collections.<String, Object>emptyMap();
            return result;
        } catch (Exception e) {
            log.error("Robot command failed: device={}, cmd={}", deviceId, command, e);
            throw new BusinessException(500, "机器狗指令执行失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> healthCheck(String robotAddr) {
        return callBridgeGet("/health?addr=" + robotAddr);
    }

    @Override
    public Map<String, Object> getStatus(String robotAddr) {
        return callBridgeGet("/status?addr=" + robotAddr);
    }

    @Override
    public Map<String, Object> getBattery(String robotAddr) {
        return callBridgeGet("/battery?addr=" + robotAddr);
    }

    @Override
    public Map<String, Object> getLocation(String robotAddr) {
        return callBridgeGet("/location?addr=" + robotAddr);
    }

    @Override
    public Map<String, Object> getRobotInfo(String robotAddr) {
        return callBridgeGet("/info?addr=" + robotAddr);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> callBridgeGet(String path) {
        String url = bridgeUrl + path;
        try {
            ResponseEntity<Map> resp = restTemplate.getForEntity(url, Map.class);
            return resp.getBody() != null ? resp.getBody() : Collections.<String, Object>emptyMap();
        } catch (Exception e) {
            log.error("Bridge call failed: url={}", url, e);
            throw new BusinessException(500, "桥接服务调用失败: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> callBridgePost(String path, Map<String, Object> body) {
        String url = bridgeUrl + path;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<Map> resp = restTemplate.postForEntity(url, entity, Map.class);
            return resp.getBody() != null ? resp.getBody() : Collections.<String, Object>emptyMap();
        } catch (Exception e) {
            log.error("Bridge call failed: url={}", url, e);
            throw new BusinessException(500, "桥接服务调用失败: " + e.getMessage());
        }
    }
}
