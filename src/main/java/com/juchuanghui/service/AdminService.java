package com.juchuanghui.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.juchuanghui.entity.AdminEntity;

/**
 * 管理员Service
 */
public interface AdminService extends IService<AdminEntity> {
    
    /**
     * 管理员登录
     */
    String login(String username, String password);
}
