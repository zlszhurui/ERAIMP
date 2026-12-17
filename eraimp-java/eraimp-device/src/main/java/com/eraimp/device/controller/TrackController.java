package com.eraimp.device.controller;

import java.util.Map;

import com.eraimp.common.result.R;
import com.eraimp.device.service.TrackService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 轨迹回放查询
 */
@RestController
@RequestMapping("/api/v1/tracks")
@RequiredArgsConstructor
public class TrackController {

  private final TrackService trackService;

  @GetMapping
  public R<Map<String, Object>> getTrack(@RequestParam String deviceCode,
      @RequestParam(required = false) String date) {
    return R.ok(trackService.getTrack(deviceCode, date));
  }
}
