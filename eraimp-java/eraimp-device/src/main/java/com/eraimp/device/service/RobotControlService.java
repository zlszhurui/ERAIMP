package com.eraimp.device.service;

import java.util.Map;

public interface RobotControlService {

    Map<String, Object> executeCommand(Long deviceId, String capabilityId, String command, Map<String, Object> params);

    Map<String, Object> healthCheck(String robotAddr);

    Map<String, Object> getStatus(String robotAddr);

    Map<String, Object> getBattery(String robotAddr);

    Map<String, Object> getLocation(String robotAddr);

    Map<String, Object> getRobotInfo(String robotAddr);

    String resolveRobotAddr(Long deviceId);
}
