package com.eraimp.device.grpc;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.eraimp.device.entity.PluginRobot;
import com.eraimp.device.mapper.PluginRobotMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

/**
 * 插件会话注册表：serial_number → 会话。
 * 同一序列号重复注册（重连）时关闭旧连接，保留新连接。
 * 设备档案（biz_plugin_robot）在注册时落库，在线状态实时由内存判定。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PluginSessionRegistry {

    private final PluginRobotMapper pluginRobotMapper;

    private final ConcurrentMap<String, PluginSession> sessions = new ConcurrentHashMap<>();

    /** 绑定新会话：落库/更新设备档案，踢掉同序列号旧连接 */
    public PluginSession bind(PluginSession session) {
        PluginSession old = sessions.put(session.getSerialNumber(), session);
        if (old != null) {
            log.info("[plugin] 序列号 {} 重复注册，关闭旧连接", session.getSerialNumber());
            old.close("replaced by new register");
        }
        upsertRobot(session);
        log.info("[plugin] 机器人注册上线: serial={} vendor={} model={} name={}",
                session.getSerialNumber(), session.getVendor(), session.getModel(), session.getRobotName());
        return session;
    }

    public PluginSession get(String serialNumber) {
        PluginSession s = sessions.get(serialNumber);
        if (s != null && s.isClosed()) {
            return null;
        }
        return s;
    }

    public void unbind(PluginSession session, String reason) {
        sessions.remove(session.getSerialNumber(), session);
        session.close(reason);
        markOffline(session.getSerialNumber());
        log.info("[plugin] 机器人离线: serial={} reason={}", session.getSerialNumber(), reason);
    }

    /** 在线会话列表（按注册时间排序） */
    public List<PluginSession> listOnline() {
        List<PluginSession> list = new ArrayList<>();
        for (PluginSession s : sessions.values()) {
            if (s.isOnline()) {
                list.add(s);
            }
        }
        list.sort(Comparator.comparingLong(PluginSession::getRegisteredAt));
        return list;
    }

    /** 全部会话快照（含心跳超时未清理的，前端可看到最近状态） */
    public Map<String, PluginSession> snapshot() {
        return new LinkedHashMap<>(sessions);
    }

    private void upsertRobot(PluginSession s) {
        try {
            PluginRobot exist = pluginRobotMapper.selectOne(
                    new QueryWrapper<PluginRobot>().eq("serial_number", s.getSerialNumber()).last("LIMIT 1"));
            PluginRobot robot = exist != null ? exist : new PluginRobot();
            robot.setSerialNumber(s.getSerialNumber());
            robot.setPluginName(s.getPluginName());
            robot.setVendor(s.getVendor());
            robot.setVersion(s.getVersion());
            robot.setDeviceType(s.getDeviceType());
            robot.setModel(s.getModel());
            robot.setRobotId(s.getRobotId());
            robot.setRobotName(s.getRobotName());
            robot.setCameraStreams(s.getCameraStreams());
            robot.setOnline(1);
            if (exist == null) {
                robot.setRegisterTime(LocalDateTime.now());
                pluginRobotMapper.insert(robot);
            } else {
                pluginRobotMapper.updateById(robot);
            }
        } catch (Exception e) {
            log.warn("[plugin] 设备档案落库失败 serial={}: {}", s.getSerialNumber(), e.getMessage());
        }
    }

    private void markOffline(String serialNumber) {
        try {
            PluginRobot exist = pluginRobotMapper.selectOne(
                    new QueryWrapper<PluginRobot>().eq("serial_number", serialNumber).last("LIMIT 1"));
            if (exist != null && Integer.valueOf(1).equals(exist.getOnline())) {
                exist.setOnline(0);
                pluginRobotMapper.updateById(exist);
            }
        } catch (Exception e) {
            log.warn("[plugin] 离线标记失败 serial={}: {}", serialNumber, e.getMessage());
        }
    }
}
