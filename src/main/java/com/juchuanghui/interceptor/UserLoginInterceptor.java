package com.juchuanghui.interceptor;

import com.juchuanghui.common.BusinessException;
import com.juchuanghui.entity.UserEntity;
import com.juchuanghui.service.UserService;
import com.juchuanghui.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 用户登录拦截器
 */
@Component
public class UserLoginInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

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
        if (!"user".equals(type)) {
            throw new BusinessException(401, "无权访问");
        }

        // 将用户信息存入request
        Long userId = jwtUtil.getUserIdFromToken(token);

        // 校验用户是否被禁用
        UserEntity user = userService.getById(userId);
        if (user == null || user.getStatus() == null || user.getStatus() == 0) {
            throw new BusinessException(403, "你已被禁用，请联系客服");
        }

        request.setAttribute("userId", userId);
        request.setAttribute("phone", jwtUtil.getPhoneFromToken(token));
        
        return true;
    }
}
