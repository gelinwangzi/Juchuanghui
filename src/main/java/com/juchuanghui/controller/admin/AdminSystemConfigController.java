package com.juchuanghui.controller.admin;

import com.juchuanghui.common.Result;
import com.juchuanghui.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 系统配置管理Controller（管理端）
 */
@RestController
@RequestMapping("/api/admin/system")
public class AdminSystemConfigController {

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

    /**
     * 更新系统配置
     */
    @PutMapping("/update")
    public Result<Void> updateConfig(@RequestBody Map<String, String> configMap) {
        systemConfigService.updateConfig(configMap);
        return Result.success();
    }
}
