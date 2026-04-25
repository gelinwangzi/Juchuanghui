package com.juchuanghui.interceptor;

import com.juchuanghui.common.BusinessException;
import com.juchuanghui.entity.AdminEntity;
import com.juchuanghui.service.AdminService;
import com.juchuanghui.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 管理员登录拦截器
 */
@Component
public class AdminLoginInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AdminService adminService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader(jwtUtil.getHeader());
        
        if (token == null || token.isEmpty()) {
            throw new BusinessException(401, "请先登录");
        }

        if (!jwtUtil.validateToken(token)) {
            throw new BusinessException(401, "登录已过期，请重新登录");
        }

        String type = jwtUtil.getTypeFromToken(token);
        if (!"admin".equals(type)) {
            throw new BusinessException(401, "无权访问");
        }

        // 将管理员信息存入request
        Long adminId = jwtUtil.getUserIdFromToken(token);

        // 校验管理员是否被禁用
        AdminEntity admin = adminService.getById(adminId);
        if (admin == null || admin.getStatus() == null || admin.getStatus() == 0) {
            throw new BusinessException(403, "你已被禁用，请联系客服");
        }

        request.setAttribute("adminId", adminId);
        
        return true;
    }
}
