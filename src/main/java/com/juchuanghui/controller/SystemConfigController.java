package com.juchuanghui.controller;

import com.juchuanghui.common.Result;
import com.juchuanghui.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 系统配置Controller（用户端）
 */
@RestController
@RequestMapping("/api/system")
public class SystemConfigController {

    @Autowired
    private SystemConfigService systemConfigService;

    /**
     * 获取系统配置
     */
    @GetMapping("/config")
    public Result<Map<String, String>> getConfig() {
        Map<String, String> config = systemConfigService.getConfig();
        return Result.success(config);
    }
}
