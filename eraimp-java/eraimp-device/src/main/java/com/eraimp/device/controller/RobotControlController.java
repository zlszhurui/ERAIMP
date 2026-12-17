package com.eraimp.device.controller;

import com.eraimp.common.result.R;
import com.eraimp.device.service.RobotControlService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/robots")
@RequiredArgsConstructor
public class RobotControlController {

    private final RobotControlService robotControlService;

    @GetMapping("/{deviceId}/health")
    public R<Map<String, Object>> healthCheck(@PathVariable Long deviceId) {
        String addr = robotControlService.resolveRobotAddr(deviceId);
        return R.ok(robotControlService.healthCheck(addr));
    }

    @GetMapping("/{deviceId}/status")
    public R<Map<String, Object>> getStatus(@PathVariable Long deviceId) {
        String addr = robotControlService.resolveRobotAddr(deviceId);
        return R.ok(robotControlService.getStatus(addr));
    }

    @GetMapping("/{deviceId}/battery")
    public R<Map<String, Object>> getBattery(@PathVariable Long deviceId) {
        String addr = robotControlService.resolveRobotAddr(deviceId);
        return R.ok(robotControlService.getBattery(addr));
    }

    @GetMapping("/{deviceId}/location")
    public R<Map<String, Object>> getLocation(@PathVariable Long deviceId) {
        String addr = robotControlService.resolveRobotAddr(deviceId);
        return R.ok(robotControlService.getLocation(addr));
    }

    @GetMapping("/{deviceId}/info")
    public R<Map<String, Object>> getRobotInfo(@PathVariable Long deviceId) {
        String addr = robotControlService.resolveRobotAddr(deviceId);
        return R.ok(robotControlService.getRobotInfo(addr));
    }

    @PostMapping("/{deviceId}/command")
    public R<Map<String, Object>> executeCommand(
            @PathVariable Long deviceId,
            @RequestBody Map<String, Object> body) {
        String capabilityId = (String) body.remove("capability_id");
        String command = (String) body.remove("command");
        Map<String, Object> params = new HashMap<>(body);
        return R.ok(robotControlService.executeCommand(deviceId, capabilityId, command, params));
    }

    @PostMapping("/{deviceId}/control/{action}")
    public R<Map<String, Object>> controlAction(
            @PathVariable Long deviceId,
            @PathVariable String action,
            @RequestBody(required = false) Map<String, Object> body) {
        String capId = "robot.control";
        String command = action;
        Map<String, Object> params = body != null ? new HashMap<>(body) : new HashMap<>();
        params.remove("addr");
        return R.ok(robotControlService.executeCommand(deviceId, capId, command, params));
    }

    @PostMapping("/{deviceId}/move")
    public R<Map<String, Object>> move(
            @PathVariable Long deviceId,
            @RequestBody Map<String, Object> body) {
        return R.ok(robotControlService.executeCommand(deviceId, "robot.control", "move", body));
    }

    @PostMapping("/{deviceId}/joystick")
    public R<Map<String, Object>> joystick(
            @PathVariable Long deviceId,
            @RequestBody Map<String, Object> body) {
        return R.ok(robotControlService.executeCommand(deviceId, "robot.control", "joystick", body));
    }

    @PostMapping("/{deviceId}/tts")
    public R<Map<String, Object>> tts(
            @PathVariable Long deviceId,
            @RequestBody Map<String, Object> body) {
        return R.ok(robotControlService.executeCommand(deviceId, "robot.media", "play_audio", body));
    }

    @PostMapping("/{deviceId}/navigate")
    public R<Map<String, Object>> navigate(
            @PathVariable Long deviceId,
            @RequestBody Map<String, Object> body) {
        return R.ok(robotControlService.executeCommand(deviceId, "robot.navigation", "navigate_to_point", body));
    }

    @PostMapping("/{deviceId}/navigate/cancel")
    public R<Map<String, Object>> cancelNavigation(@PathVariable Long deviceId) {
        return R.ok(robotControlService.executeCommand(deviceId, "robot.navigation", "cancel_navigation", null));
    }

    @PostMapping("/{deviceId}/slam/start")
    public R<Map<String, Object>> startSlam(
            @PathVariable Long deviceId,
            @RequestBody Map<String, Object> body) {
        return R.ok(robotControlService.executeCommand(deviceId, "robot.map", "start_mapping", body));
    }

    @PostMapping("/{deviceId}/slam/complete")
    public R<Map<String, Object>> completeSlam(
            @PathVariable Long deviceId,
            @RequestBody Map<String, Object> body) {
        return R.ok(robotControlService.executeCommand(deviceId, "robot.map", "complete_mapping", body));
    }

    @PostMapping("/{deviceId}/slam/cancel")
    public R<Map<String, Object>> cancelSlam(@PathVariable Long deviceId) {
        return R.ok(robotControlService.executeCommand(deviceId, "robot.map", "cancel_mapping", null));
    }

    @PostMapping("/{deviceId}/patrol/start")
    public R<Map<String, Object>> startPatrol(@PathVariable Long deviceId) {
        return R.ok(robotControlService.executeCommand(deviceId, "robot.patrol", "start_patrol", null));
    }

    @PostMapping("/{deviceId}/patrol/stop")
    public R<Map<String, Object>> stopPatrol(@PathVariable Long deviceId) {
        return R.ok(robotControlService.executeCommand(deviceId, "robot.patrol", "stop_patrol", null));
    }

    @PostMapping("/{deviceId}/rgb")
    public R<Map<String, Object>> setRgbLight(
            @PathVariable Long deviceId,
            @RequestBody Map<String, Object> body) {
        return R.ok(robotControlService.executeCommand(deviceId, "robot.peripherals", "set_rgb_light", body));
    }

    @PostMapping("/{deviceId}/headlight")
    public R<Map<String, Object>> setHeadlight(
            @PathVariable Long deviceId,
            @RequestBody Map<String, Object> body) {
        return R.ok(robotControlService.executeCommand(deviceId, "robot.peripherals", "set_headlight", body));
    }

    @PostMapping("/{deviceId}/expression")
    public R<Map<String, Object>> playExpression(
            @PathVariable Long deviceId,
            @RequestBody Map<String, Object> body) {
        return R.ok(robotControlService.executeCommand(deviceId, "robot.peripherals", "play_expression", body));
    }
}
