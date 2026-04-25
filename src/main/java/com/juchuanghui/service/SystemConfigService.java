package com.juchuanghui.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.juchuanghui.entity.SystemConfigEntity;

import java.util.Map;

/**
 * 系统配置Service
 */
public interface SystemConfigService extends IService<SystemConfigEntity> {
    
    /**
     * 获取系统配置
     */
    Map<String, String> getConfig();
    
    /**
     * 更新系统配置
     */
    void updateConfig(Map<String, String> configMap);
}
