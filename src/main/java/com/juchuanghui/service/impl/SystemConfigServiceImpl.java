package com.juchuanghui.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.juchuanghui.entity.SystemConfigEntity;
import com.juchuanghui.mapper.SystemConfigMapper;
import com.juchuanghui.service.SystemConfigService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统配置Service实现
 */
@Service
public class SystemConfigServiceImpl extends ServiceImpl<SystemConfigMapper, SystemConfigEntity> implements SystemConfigService {

    @Override
    public Map<String, String> getConfig() {
        List<SystemConfigEntity> configs = this.list();
        Map<String, String> configMap = new HashMap<>();
        for (SystemConfigEntity config : configs) {
            configMap.put(config.getConfigKey(), config.getConfigValue());
        }
        return configMap;
    }

    @Override
    public void updateConfig(Map<String, String> configMap) {
        for (Map.Entry<String, String> entry : configMap.entrySet()) {
            SystemConfigEntity config = this.getOne(new LambdaQueryWrapper<SystemConfigEntity>()
                    .eq(SystemConfigEntity::getConfigKey, entry.getKey()));
            
            if (config != null) {
                config.setConfigValue(entry.getValue());
                this.updateById(config);
            } else {
                // key 不存在则插入新记录
                SystemConfigEntity newConfig = new SystemConfigEntity();
                newConfig.setConfigKey(entry.getKey());
                newConfig.setConfigValue(entry.getValue());
                newConfig.setConfigDesc(entry.getKey());
                this.save(newConfig);
            }
        }
    }
}
