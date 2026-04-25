package com.juchuanghui.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.juchuanghui.entity.UserEntity;

/**
 * 用户Service
 */
public interface UserService extends IService<UserEntity> {
    
    /**
     * 发送验证码
     */
    void sendCode(String phone);
    
    /**
     * 用户登录
     */
    String login(String phone, String code);
    
    /**
     * 获取用户信息
     */
    UserEntity getUserInfo(Long userId);
}
