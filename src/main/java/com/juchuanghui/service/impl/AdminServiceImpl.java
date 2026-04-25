package com.juchuanghui.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.juchuanghui.common.BusinessException;
import com.juchuanghui.entity.AdminEntity;
import com.juchuanghui.mapper.AdminMapper;
import com.juchuanghui.service.AdminService;
import com.juchuanghui.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 管理员Service实现
 */
@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, AdminEntity> implements AdminService {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public String login(String username, String password) {
        // 查询管理员
        AdminEntity admin = this.getOne(new LambdaQueryWrapper<AdminEntity>()
                .eq(AdminEntity::getUsername, username));
        
        if (admin == null) {
            throw new BusinessException("账户不存在");
        }

        if (admin.getStatus() == 0) {
            throw new BusinessException("你已被禁用，请联系客服");
        }

        // 验证密码（BCrypt加密）
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        if (!encoder.matches(password, admin.getPassword())) {
            throw new BusinessException("密码错误");
        }

        // 生成Token
        return jwtUtil.generateToken(admin.getId(), admin.getUsername(), "admin");
    }
}
