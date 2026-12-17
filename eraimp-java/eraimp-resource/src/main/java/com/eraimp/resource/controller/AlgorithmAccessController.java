package com.eraimp.resource.controller;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.eraimp.common.result.R;

import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 应用中心抽帧推理 API 接入（算法接入）
 *
 * 协议：gRPC algorithm.AlgorithmService/predict（端口 50052，以实际部署为准）
 * 当前为桩实现：服务地址 / apiKey / appID 对照表 / .proto 待客户协调交付，
 * gRPC 客户端联调后替换 predict-test 与 test-connection 的真实链路。
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/algorithm")
public class AlgorithmAccessController {

  /** 接入配置（内存态，服务重启丢失；待客户交付正式地址后改为落库） */
  private static final Map<String, Object> CONFIG = new ConcurrentHashMap<>();

  @GetMapping("/config")
  public R<Map<String, Object>> getConfig() {
    return R.ok(new HashMap<>(CONFIG));
  }

  @PutMapping("/config")
  public R<Map<String, Object>> saveConfig(@RequestBody Map<String, Object> body) {
    CONFIG.clear();
    CONFIG.putAll(body);
    log.info("算法接入配置已保存: endpoint={}, apiKey=***", body.get("endpoint"));
    return R.ok(new HashMap<>(CONFIG));
  }

  /**
   * 能力库：118 项能力（2.1~2.118）暂由前端内置清单提供，
   * 后端能力注册表（appID 对照）建立后切换为数据库查询。
   */
  @GetMapping("/capabilities")
  public R<Map<String, Object>> listCapabilities() {
    Map<String, Object> data = new HashMap<>();
    data.put("rows", java.util.Collections.emptyList());
    data.put("total", 0);
    data.put("source", "backend-capability-registry-pending");
    return R.ok(data);
  }

  /**
   * 连通测试：对配置的 gRPC 服务地址做真实 TCP 探测。
   * apiKey 鉴权与 gRPC 语义校验待客户端联调后补充。
   */
  @PostMapping("/test-connection")
  public R<Map<String, Object>> testConnection(@RequestBody Map<String, Object> body) {
    Map<String, Object> result = new HashMap<>();
    String endpoint = String.valueOf(body.getOrDefault("endpoint", ""));
    if (endpoint == null || endpoint.isEmpty() || "null".equals(endpoint)) {
      result.put("ok", false);
      result.put("message", "服务地址未配置 —— 待客户协调提供推理服务 IP:端口（文档仅标注 50052，以实际部署为准）");
      return R.ok(result);
    }
    String[] parts = endpoint.split(":");
    if (parts.length != 2) {
      result.put("ok", false);
      result.put("message", "地址格式错误，应为 ip:port（如 36.140.161.xxx:50052）");
      return R.ok(result);
    }
    String host = parts[0].trim();
    int port;
    try {
      port = Integer.parseInt(parts[1].trim());
    } catch (NumberFormatException e) {
      result.put("ok", false);
      result.put("message", "端口格式错误: " + parts[1]);
      return R.ok(result);
    }
    long start = System.currentTimeMillis();
    try (Socket socket = new Socket()) {
      socket.connect(new InetSocketAddress(host, port), 5000);
      long cost = System.currentTimeMillis() - start;
      result.put("ok", true);
      result.put("message", "TCP 通道连通（耗时 " + cost + "ms）；apiKey 鉴权与 gRPC 语义待完整联调");
      log.info("算法接入连通测试成功: {}", endpoint);
    } catch (Exception e) {
      long cost = System.currentTimeMillis() - start;
      result.put("ok", false);
      result.put("message", "连接失败（" + e.getClass().getSimpleName() + ": " + e.getMessage() + "，耗时 " + cost + "ms）—— 请确认地址正确及网络已开通");
      log.warn("算法接入连通测试失败: {}, {}", endpoint, e.getMessage());
    }
    return R.ok(result);
  }

  /**
   * 推理测试桩：按文档响应格式返回空 marks，
   * 前端在 marks 为空时本地模拟识别框用于演示；gRPC 客户端联调后替换为真实调用。
   */
  @PostMapping("/predict-test")
  public R<Map<String, Object>> predictTest(@RequestBody Map<String, Object> body) {
    Map<String, Object> data = new HashMap<>();
    data.put("imageID", "stub-" + System.currentTimeMillis());
    data.put("marks", java.util.Collections.emptyList());

    Map<String, Object> result = new HashMap<>();
    result.put("code", 0);
    result.put("msg", "推理链路待联调（gRPC 客户端开发中，待客户交付服务地址与 proto）");
    result.put("result", 1);
    result.put("data", data);
    return R.ok(result);
  }
}
