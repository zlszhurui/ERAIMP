package com.eraimp.resource.controller;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.resource.entity.ApiKey;
import com.eraimp.resource.service.OpsDataService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 开放平台（Webhook 订阅 + API 密钥）
 */
@RestController
@RequestMapping("/api/v1/open")
@RequiredArgsConstructor
public class OpenPlatformController {

  private final OpsDataService opsDataService;

  @GetMapping("/webhooks")
  public R<PageResult<Map<String, Object>>> pageWebhooks(@RequestParam Map<String, String> params) {
    return R.ok(opsDataService.pageWebhooks(params));
  }

  @PostMapping("/webhooks")
  public R<Map<String, Object>> createWebhook(@RequestBody Map<String, Object> body) {
    return R.ok(opsDataService.createWebhook(body));
  }

  @PutMapping("/webhooks/{hookId}")
  public R<Map<String, Object>> updateWebhook(@PathVariable Long hookId, @RequestBody Map<String, Object> body) {
    return R.ok(opsDataService.updateWebhook(hookId, body));
  }

  @DeleteMapping("/webhooks/{hookId}")
  public R<Void> deleteWebhook(@PathVariable Long hookId) {
    opsDataService.deleteWebhook(hookId);
    return R.ok();
  }

  @PutMapping("/webhooks/{hookId}/toggle")
  public R<Map<String, Object>> toggleWebhook(@PathVariable Long hookId, @RequestParam boolean active) {
    return R.ok(opsDataService.toggleWebhook(hookId, active));
  }

  @GetMapping("/api-keys")
  public R<PageResult<ApiKey>> pageApiKeys(@RequestParam Map<String, String> params) {
    return R.ok(opsDataService.pageApiKeys(params));
  }

  @PostMapping("/api-keys")
  public R<Map<String, Object>> createApiKey(@RequestBody Map<String, Object> body) {
    return R.ok(opsDataService.createApiKey(body));
  }

  @PutMapping("/api-keys/{keyId}/revoke")
  public R<Void> revokeApiKey(@PathVariable Long keyId) {
    opsDataService.revokeApiKey(keyId);
    return R.ok();
  }
}
