package com.eraimp.resource.controller;

import java.util.Map;

import com.eraimp.common.result.PageResult;
import com.eraimp.common.result.R;
import com.eraimp.resource.entity.Tenant;
import com.eraimp.resource.service.OpsDataService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 租户管理
 */
@RestController
@RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor
public class TenantController {

  private final OpsDataService opsDataService;

  @GetMapping
  public R<PageResult<Tenant>> pageTenants(@RequestParam Map<String, String> params) {
    return R.ok(opsDataService.pageTenants(params));
  }
}
